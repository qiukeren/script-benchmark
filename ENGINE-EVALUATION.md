# Java 脚本引擎评估（JDK 19）

> 日期：2026-12-03
> 主机：`192.168.2.31`（Intel Celeron J3160，4 核，7.8G 内存，Linux）
> 镜像：构建 `maven:3.9.0-eclipse-temurin-19`，运行 `openjdk:19-ea-19-jdk-slim`
> JDK：Eclipse Adoptium 19.0.2
> 工程：`jdk19-nashorn`，旧 benchmark 与引擎评估合并为同一个 jar
> 扩展：多语言 / fib / Java / JShell 基准见 [LANGUAGE-EVALUATION.md](./LANGUAGE-EVALUATION.md)

## 1. 验证口径

- 旧矩阵：Nashorn、Groovy（JSR-223），`MAX_SECOND=10~20`，`MAX_ROUND=500~2000`
- 新引擎：fibonacci(10) 500 轮、fibonacci(20) 20 轮；JShell 单独降到 30/3 轮
- 每个引擎测两件事：
  1. **class 形式**：`public class Fibonacci { public int execute(int n) }` 编译一次后反复调用
  2. **函数形式**：定义函数/方法后反复调用
- 表中 `avg µs` 为单次调用耗时，越小越好；`compile ms` 为首次编译耗时
- Celeron 性能较弱，绝对值比开发机高约一个数量级；**同一台机器上的相对排名有效**

## 2. 需求符合度

| 项目 | class 形式 | 函数形式 | 预编译 | 结论 |
|---|---|---|---|---|
| **java-scriptengine**（`ch.obermuhlner`） | ✅ 脚本就是一个 Java 类 | ❌ Java 语法没有顶层函数 | ✅ `Compilable` | class 形式首选之一；入口需无参方法 / `Supplier` / `Runnable` 或构造策略 |
| **liquor**（`org.noear`） | ✅ `DynamicCompiler` 编译 `public class` | ❌ 无顶层函数 | ✅ `DynamicCompiler.compile()` | 性能接近 Java；但 JSR-223 的 `ScriptEngine` **不是 Compilable**，class 形式要用 compiler API |
| **sormuras java-compiler-script-engine** | ⚠️ 只支持**方法体 / 局部类**，不能声明 `public class` | ❌ | ✅ `Compilable` | 实测最快；但项目 2019 年后无更新，且脚本不是完整类 |
| **spel-scriptengine** | ❌ | ❌ | ✅ `Compilable` | SpEL 只能写表达式；适合条件，不适合类/函数 |
| **jshell-scriptengine** | ✅ 片段里可声明类 | ✅ 片段里可声明方法 | ⚠️ `Compilable`，但每次 eval 重放整个片段，且不同 `CompiledScript` 之间不共享状态 | 语法支持最好，**性能不适合高频链路**（单次 2~5.6 秒） |
| **Groovy**（对照） | ✅ `GroovyClassLoader.parseClass` | ✅ `def fibonacci(n)` | ✅ 类可预编译；函数可 `GroovyShell.parse` | 唯一同时原生支持 class + 函数的主流选择；但比编译型 Java 引擎慢 |
| **Nashorn**（保留） | ⚠️ 仅 ES6 class（未纳入本轮类基准） | ✅ JS function | ✅ `Compilable` | 继续保留；函数形式编译后 0.33ms（fib10） |
| **SpEL 直接使用**（对照） | ❌ | ❌ | ✅ 表达式 parse 一次 | 报警条件的最佳选择：安全、无代码执行 |

> 关键区分：requirement 1 要求“能写成 `public class`”。只有 **java-scriptengine、liquor、jshell、Groovy** 满足；sormuras 只能写方法体/局部类，SpEL 完全不行。

## 3. 实测性能（192.168.2.31 / JDK19）

| 引擎 | 形式 | fib(10) avg µs | fib(20) avg µs | compile ms | 备注 |
|---|---|---:|---:|---:|---|
| java-baseline | class | 10.5 | 136.6 | 4800 | javac 一次 + 反射调用，基准线 |
| sormuras | class（局部类） | **16.6** | 425.7 | 990 / 660 | 最快脚本引擎，但只支持方法体 |
| liquor | class | **24.1** | 314.7 | 681 | `DynamicCompiler` 编译完整类 |
| java-scriptengine | class | 84.2 | 374.8 | 730 / 539 | 接近 Java，class 入口约束 |
| Groovy | class（预编译） | 682.2 | 535.0 | 3855 | `GroovyClassLoader` + 反射调用 |
| Groovy | function | 599.5 | 748.9 | 159 | `GroovyShell.parse` + `invokeMethod` |
| SpEL | expression | 65.9 | — | 65.7 | 报警条件表达式 |
| Nashorn | compiled script | 333（500 轮冷平均） | 4,490,061 (fib40) | — | 旧矩阵；100k 轮热平均见 3.1；未编译 fib10 90,366µs |
| Groovy JSR-223 | compiled script | 3,391 | — | — | 旧矩阵；比 GroovyClassLoader 慢 5 倍 |
| JShell | class | 2,028,569 | 3,422,674 | 238 / 4 | ≈2.0s / 3.4s 每次 |
| JShell | function | 5,573,314 | — | 14 | ≈5.6s 每次 |

说明：

- Groovy class 的 682µs 包含 `Method.invoke` 的反射开销；Java baseline 也用反射，因此对比公平。
- Liquor / sormuras / java-scriptengine 都是“编译成字节码后直接调用”，所以接近 Java baseline。
- JShell 的数字来自 JSR-223 的 `CompiledScript.eval`：每次 eval 会重放整个片段并重新编译，导致秒级耗时；这不是 JShell 本身执行 fib 的耗时，而是该 script engine 的调用模型问题。
- SpEL 的 65.9µs 是 Celeron 上的表达式求值；开发机（M 系列）约 6~8µs。
- fib(20) 只有 20 轮（JShell 3 轮），JIT/GC 波动较大；Groovy 的 fib(20) 数值仅作量级参考，不要用于精确排名。

### 3.1 为什么 README 里的 Nashorn 看起来快很多

README 的 `0.004ms` 是 **100,000 轮**的平均值，且主机是 Oracle 17 / 服务器级 CPU；本轮为了控制 Celeron 上的总时长，旧矩阵只跑 500 轮（`MAX_ROUND=500`），样本主要落在 Nashorn 的**解释执行/冷启动**阶段。

同一份 `scripts/javascript/fibonacci-10.js`、同一台 192.168.2.31、同一 JDK19，单独复测：

| 轮数 | 平均 |
|---|---:|
| 500 | 187.6 µs |
| 5,000 | 60.2 µs |
| 100,000 | 10.7 µs |

结论：

1. **JIT 预热是主因**：Nashorn 编译后的脚本仍需被 JIT 优化，轮数越多平均越低；500 轮平均值不能和 README 的 100k 直接比较。
2. **CPU 差异是次因**：同样是 100k 热平均，Celeron J3160 为 10.7µs，README 主机为约 4µs，差距约 2.7 倍，符合两颗 CPU 的单线程差距。
3. **fib(40) 没有编译收益**：单次调用本身极大，JIT 摊不薄，README 中 fib40 的 Compiled 反而略慢（1288ms vs 1104ms），也印证了这一点。

所以 README 的 Nashorn 数字没有错，是**测量口径不同**；后续如果要做跨版本对比，Nashorn 必须统一用 100k 轮或先做固定轮数预热。

## 4. 建议

按用途选：

1. **报警条件 / 判异表达式**：用 **SpEL**。
   - 只读上下文、无 `T()`、无构造器、无方法调用、无循环
   - 单次 ~66µs（Celeron），比任何 class/function 方案都轻
   - 不需要用户写类或函数

2. **确实需要用户写 class**：
   - 优先 **java-scriptengine**：API 简单、`Compilable`、接近 Java 性能
   - 需要完整 Java 编译能力（任意类、任意方法）用 **liquor** `DynamicCompiler`；不要用它的 JSR-223 `eval` 做预编译
   - **sormuras** 最快，但脚本只能写方法体/局部类，且项目已停更，不建议作为长期依赖

3. **确实需要函数形式**：
   - **Groovy**（`def fibonacci(n)`）或 **Nashorn**（JS function）
   - Java 语法引擎（java-scriptengine / liquor / sormuras）都不支持顶层函数，只能包在类里

4. **不建议**：JShell script engine 用于每 trace / 每次事件的热路径；单次秒级。

## 5. 合并结论

- 旧 benchmark 可以合并：`jdk19-nashorn` 同一个 jar 同时跑旧矩阵（Nashorn、Groovy）和新引擎评估。
- 已删除 `jdk17-nashorn`、`jdk8-nashorn` 和对应 Dockerfile，仅保留 JDK19；Nashorn 仍保留。
- `Dockerfile-jdk19` 使用 `maven:3.9.0-eclipse-temurin-19` 构建、`openjdk:19-ea-19-jdk-slim` 运行。
- 远程 Maven 下载过慢，额外提供 `Dockerfile-jdk19-fast`：本地构建好的 jar 直接进镜像，镜像仍基于 `maven:3.9.0-eclipse-temurin-19`。

## 6. 复现

```bash
# 本地构建（JDK19）
mvn -f jdk19-nashorn/pom.xml clean package -DskipTests

# 只跑 SpEL
docker run --rm -e BENCH_ONLY=spel -e SKIP_MATRIX=1 bench-fast

# 只跑旧矩阵（Nashorn / Groovy）
docker run --rm -e SKIP_ENGINE=1 -e MAX_SECOND=10 -e MAX_ROUND=500 bench-fast

# 全量
docker run --rm -e MAX_SECOND=20 -e MAX_ROUND=2000 \
  -e BENCH_ROUNDS_SMALL=500 -e BENCH_ROUNDS_LARGE=20 bench-fast
```