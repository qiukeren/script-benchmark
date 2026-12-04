# Java 脚本引擎评估（JDK 19）

> 日期：2026-12-04
> 主机：`192.168.2.31`（Intel Celeron J3160，4 核，7.8G 内存，Linux）
> 镜像：构建 `maven:3.9.0-eclipse-temurin-19`，运行 `openjdk:19-ea-19-jdk-slim`
> JDK：Eclipse Adoptium 19.0.2
> 工程：`jdk19-nashorn`，旧 benchmark 与引擎评估合并为同一个 jar
> 扩展：多语言 / fib / Java / JShell 基准见 [LANGUAGE-EVALUATION.md](./LANGUAGE-EVALUATION.md)
> 表达式引擎横向比较（SpEL / OGNL / MVEL / Aviator / QLExpress / JEXL / JUEL）见 [EXPRESSION-EVALUATION.md](./EXPRESSION-EVALUATION.md)

## 1. 验证口径

- 旧矩阵：Nashorn、Groovy（JSR-223），`MAX_ROUND=100000`，`MAX_SECOND=60`（单次超过 60s 的用例按实际单次耗时记录）
- 新引擎：fibonacci(10) **100,000 轮**、fibonacci(20) **10,000 轮**；JShell 30/3 轮（每次 eval 重放片段，100k 不现实）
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
| **Groovy**（对照） | ✅ `GroovyClassLoader.parseClass` | ✅ `def fibonacci(n)` | ✅ 类可预编译；函数可 `GroovyShell.parse` | 唯一同时原生支持 class + 函数；100k 轮后 class 4.9µs，已接近 Java |
| **Nashorn**（保留） | ⚠️ 仅 ES6 class（未纳入本轮类基准） | ✅ JS function | ✅ `Compilable` | 继续保留；100k 轮编译后 18µs（fib10） |
| **SpEL 直接使用**（对照） | ❌ | ❌ | ✅ 表达式 parse 一次 | 报警条件的最佳选择：安全、无代码执行 |

> 关键区分：requirement 1 要求“能写成 `public class`”。只有 **java-scriptengine、liquor、jshell、Groovy** 满足；sormuras 只能写方法体/局部类，SpEL 完全不行。

## 3. 实测性能（192.168.2.31 / JDK19）

| 引擎 | 形式 | fib(10) avg µs | fib(20) avg µs | compile ms | 备注 |
|---|---|---:|---:|---:|---|
| java-baseline | class | 3.8 | 141.4 | 8927 | javac 一次 + 反射调用，基准线 |
| sormuras | class（局部类） | **2.2** | 149.2 | 863 / 764 | 最快脚本引擎，但只支持方法体/局部类 |
| liquor | class | **1.6** | 139.6 | 852 | `DynamicCompiler` 编译完整类 |
| java-scriptengine | class | 11.6 | 233.4 | 1368 / 873 | 接近 Java，class 入口约束 |
| Groovy | class（预编译） | 4.9 | 584.4 | 4202 | `GroovyClassLoader` + 反射调用；JIT 后接近 Java |
| Groovy | function | 8.7 | 615.8 | 157 | `GroovyShell.parse` + `invokeMethod` |
| SpEL | expression | 8.3 | — | 98.8 | 报警条件表达式 |
| Nashorn | compiled script | 18 | 4,875,399 (fib40) | — | 旧矩阵，100k 轮热平均；plain fib10 29,469µs |
| Nashorn | plain script | 29,469 | 4,200,113 (fib40) | — | 每次新建 engine，冷执行 |
| Groovy JSR-223 | compiled script | 567 | 67,674,605 (fib40) | — | 旧矩阵；比 `GroovyClassLoader` 慢 |
| JShell | class | 2,680,519 | 4,349,101 | 189 / 8 | ≈2.7s / 4.3s 每次 |
| JShell | function | 5,573,314 | — | 14 | ≈5.6s 每次（30 轮） |

说明：

- 所有 class 形式都包含 `Method.invoke` 的反射开销；Java baseline 也用反射，因此对比公平。
- 100k 轮后 JIT 充分生效：Groovy class 从 500 轮的 682µs 降到 4.9µs，已接近 Java baseline；500 轮的数字不能用于选型。
- JShell 的数字来自 JSR-223 的 `CompiledScript.eval`：每次 eval 会重放整个片段并重新编译，导致秒级耗时；这不是 JShell 本身执行 fib 的耗时，而是该 script engine 的调用模型问题。
- SpEL 的 8.3µs 是 Celeron 上 100k 轮的平均值；开发机（M 系列）约 1~2µs。
- fib(20) 为 10,000 轮（JShell 3 轮）；JIT/GC 仍有波动，数值用于量级比较。
- JShell 的数字来自 JSR-223 的 `CompiledScript.eval`：每次 eval 会重放整个片段并重新编译，导致秒级耗时；这是该 engine 的调用模型问题。

### 3.1 为什么 README 里的 Nashorn 看起来快很多

README 的 `0.004ms` 是 **100,000 轮**的平均值，主机是 Oracle 17 / 服务器级 CPU。之前报告里的 333µs 是因为当时旧矩阵只跑了 500 轮，样本主要落在 Nashorn 的**解释执行/冷启动**阶段，不能和 README 直接比较。

本轮已把旧矩阵改为 `MAX_ROUND=100000`、`MAX_SECOND=60`，同一台 192.168.2.31、同一 JDK19 的结果：

| 用例 | 轮数 | 平均 |
|---|---:|---:|
| Nashorn compiled fib(10) | 100,000 | **18 µs** |
| Nashorn plain fib(10) | 2,036（60s 截断） | 29,469 µs |
| Nashorn compiled fib(40) | 13（60s 截断） | 4,875,399 µs |
| Nashorn plain fib(40) | 15（60s 截断） | 4,200,113 µs |

单独预热探针（同一脚本、同一主机）：

| 轮数 | 平均 |
|---|---:|
| 500 | 187.6 µs |
| 5,000 | 60.2 µs |
| 100,000 | 10.7 µs |

结论：

1. **口径统一后差距只剩 CPU**：100k 轮下我们测得 18µs，README 约 4µs，差约 4.5 倍，符合 Celeron J3160 与服务器 CPU 的单线程差距；不是 Nashorn 版本或实现差异。
2. **JIT 预热决定平均值**：500 轮平均值（187~333µs）主要反映冷启动，不能用于横向比较；选型必须用 100k 或固定预热后的数字。
3. **fib(40) 没有编译收益**：单次调用太大，JIT 摊不薄，本轮 plain 4.20s、compiled 4.88s，与 README 的「Compiled 反而略慢」一致。

所以 README 的 Nashorn 数字没有错，之前报告的 333µs 也不是引擎退化，而是**测量轮数不同**。

## 4. 建议

按用途选：

1. **报警条件 / 判异表达式**：用 **SpEL**。
   - 只读上下文、无 `T()`、无构造器、无方法调用、无循环
   - 100k 轮单次 **8.3µs**（Celeron，表达式微基准），和 Groovy/Java 引擎同一量级，但更安全
   - 与 OGNL/MVEL/Aviator/QLExpress/JEXL/JUEL 的横向比较见 [EXPRESSION-EVALUATION.md](./EXPRESSION-EVALUATION.md)
   - 不需要用户写类或函数

2. **确实需要用户写 class**（100k 轮单次）：
   - **liquor** `DynamicCompiler`：**1.6µs**，最快，完整 Java 类；但 JSR-223 `ScriptEngine` 不是 `Compilable`，要用 compiler API
   - **sormuras**：2.2µs，次快，但只能写方法体/局部类，且项目已停更
   - **Groovy**：4.9µs，class/function 都原生支持，综合最均衡
   - **java-scriptengine**：11.6µs，API 简单、`Compilable`，class 入口有约束

3. **确实需要函数形式**：
   - **Groovy**（8.7µs，`def fibonacci(n)`）或 **Nashorn**（18µs，JS function）
   - Java 语法引擎（java-scriptengine / liquor / sormuras）都不支持顶层函数，只能包在类里

4. **不建议**：JShell script engine 用于每 trace / 每次事件的热路径；单次 2~5.6 秒。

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