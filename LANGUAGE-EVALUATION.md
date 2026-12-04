# 多语言 / 引擎基准（Java、JShell、JS、Lua、表达式引擎）

> 日期：2026-12-04
> 工程：`jdk19-nashorn`（合并进现有 benchmark jar）
> 主机：Apple M4（10 核），macOS aarch64
> JDK：Zulu 19.0.2+7（非 GraalVM）
> 入口：`org.benchmark.LanguageBench`，`Main` 默认在 EngineBench 之后执行
>
> 与 [ENGINE-EVALUATION.md](./ENGINE-EVALUATION.md) 的区别：那边测 class/function 入口和 JSR-223 的 JShell ScriptEngine；这里统一用表达式 + fib 场景，JShell 直接使用 JDK `jdk.jshell` API。
> SpEL/OGNL/MVEL/Aviator/QLExpress/JEXL/JUEL 的专项横向比较见 [EXPRESSION-EVALUATION.md](./EXPRESSION-EVALUATION.md)。

---

## 1. 范围

| 引擎 | 语言 / 类型 | 版本 |
|---|---|---|
| Java 直写 | 编译后的 Java 方法 | JDK 19 |
| Java 动态编译 (javac) | `ToolProvider.getSystemJavaCompiler()` 编译一次 + 接口调用 | JDK 19 |
| Liquor DynamicCompiler | `org.noear.liquor` 编译一次 + 接口调用 | 1.6.8 |
| JShell | JDK JShell API | JDK 19 |
| Nashorn | JavaScript | 15.7 |
| GraalJS | JavaScript | 22.0（普通 JDK，解释模式） |
| Rhino | JavaScript | 1.7.14 |
| Groovy | JVM 语言 | 4.0.26 |
| LuaJ | Lua | 3.0.1 |
| Aviator | 表达式引擎 | 5.4.3 |
| JEXL | 表达式引擎 | 3.4.0 |
| SpEL | 表达式引擎 | 6.2.6 |

---

## 2. 场景与方法

| 场景 | 逻辑 |
|---|---|
| 算术表达式 | `a * (a + b) + 3 > 10` |
| 字符串包含 | `name` 是否包含 `"eqp"` |
| 条件组合 | `prev != 5.0 && cur == 5.0` |
| fib(20) | 递归计算第 20 个斐波那契数（6765） |

- 输入对象复用，每轮 eval 前修改字段，避免 JIT 常量折叠
- 前 3 个场景：预热 10,000 次，测量 100,000 次 × 5 轮
- fib(20)：预热 300 次，测量 2,000 次 × 5 轮
- 首次编译/初始化耗时单独统计，不计入 eval
- 整个进程重复 5 次，取中位数
- 计时使用线程 CPU 时间（`ThreadMXBean`），单线程
- 循环内不做 JSON、不打日志、不创建业务对象
- Java / JShell 也走同一套输入和计时逻辑；JShell 每次都重新编译片段，因此单独使用低轮数

---

## 3. 结果（线程 CPU，µs/op，5 次进程 × 5 轮中位数）

| 引擎 | 算术表达式 | 字符串包含 | 条件组合 | fib(20) | 三场景均值 |
|---|---:|---:|---:|---:|---:|
| Java 动态编译 (javac) | 0.007 | 0.008 | 0.009 | **11.988** | **0.008** |
| Liquor DynamicCompiler | 0.008 | 0.010 | 0.009 | **10.226** | **0.009** |
| Java 直写 (baseline) | 0.006 | 0.022 | 0.009 | **9.594** | **0.012** |
| Groovy 4.0.26 | 0.024 | 0.029 | 0.017 | **46.154** | **0.021** |
| Rhino 1.7.14 (JS) | 0.052 | 0.071 | 0.034 | **126.899** | **0.051** |
| Nashorn 15.7 (JS) | 0.080 | 0.052 | 0.061 | **43.961** | **0.065** |
| Aviator 5.4.3 | 0.212 | 0.073 | 0.079 | — | **0.124** |
| LuaJ 3.0.1 (Lua) | 0.147 | 0.147 | 0.071 | **797.391** | **0.128** |
| GraalJS 22.0 (JS) | 0.242 | 0.211 | 0.196 | **1082.382** | **0.217** |
| JEXL 3.4.0 | 0.488 | 0.329 | 0.288 | — | **0.369** |
| SpEL 6.2.6 | 0.464 | 0.547 | 0.331 | — | **0.456** |
| JShell (JDK 19) | 8529.000 | 8700.350 | 8783.300 | **10852.200** | **8758.633** |

Aviator / JEXL / SpEL 没有等价的用户自定义递归函数，fib 记为 `—`。

### 首次编译 / 初始化（中位数）

| 引擎 | ms |
|---|---:|
| Java 直写 (baseline) | 0.0 |
| Aviator 5.4.3 | 2.5 |
| LuaJ 3.0.1 | 5.8 |
| SpEL 6.2.6 | 9.6 |
| Rhino 1.7.14 | 47.4 |
| JEXL 3.4.0 | 63.2 |
| Liquor DynamicCompiler | **106.6** |
| JShell | 168.3 |
| Nashorn 15.7 | 211.2 |
| Groovy 4.0.26 | 265.1 |
| GraalJS 22.0 | 298.2 |
| Java 动态编译 (javac) | **418.1** |

动态编译的 eval 数字不包含这段编译时间；如果脚本只执行一两次，编译成本必须计入总成本。

---

## 4. 结论

1. **Java 直写是基线**：表达式约 6–22 ns，fib(20) 约 9.6 µs，比脚本引擎快 4–5 倍。
2. **热编译 Java 接近直写**：javac 动态编译一次后 fib(20) 约 12 µs，Liquor 约 10.2 µs；单次编译成本分别约 418 ms / 107 ms，适合启动时编译、长期复用。
3. **Groovy 最接近 Java**：表达式 8–20 ns，fib(20) 47 µs，与 Nashorn 的 43 µs 基本同档。
4. **Nashorn / Rhino 适合当前 FDC**：表达式 0.05–0.09 µs，fib(20) 43 / 131 µs；Nashorn 递归更快。
5. **LuaJ / GraalJS 的解释器在递归上明显慢**：fib(20) 0.83 / 1.15 ms；GraalJS 上 GraalVM 后需重测。
6. **JShell 不适合热路径**：每次 `JShell.eval` 都编译/重放片段，单次约 7–11 ms。它适合交互式验证，不适合每次 trace/事件调用。
7. 表达式引擎（Aviator / JEXL / SpEL）在简单判断上可用，但没有等价递归函数；SpEL 的字符串方法调用最贵。

---

## 5. 运行

独立运行：

```bash
cd jdk19-nashorn
mvn -q -DskipTests compile dependency:build-classpath -Dmdep.outputFile=cp.txt
java -Xms1g -Xmx2g -cp "target/classes:$(cat cp.txt)" org.benchmark.LanguageBench
```

通过主程序（Docker/全量）：

```bash
# 默认执行：EngineBench -> LanguageBench -> 旧矩阵
java -jar target/jdk19-bench.jar

# 只跑多语言基准，跳过旧矩阵和 EngineBench
SKIP_MATRIX=1 SKIP_ENGINE=1 java -jar target/jdk19-bench.jar

# 跑完整但不跑多语言基准
SKIP_LANGUAGE_BENCH=1 java -jar target/jdk19-bench.jar
```

JShell 使用 JDK 自带 `jdk.jshell`，普通 JDK 19 镜像即可。

---

## 6. 限制

- 不是 JMH；适合看量级和排序，不适合纳秒级回归门禁。
- GraalJS 在普通 JDK 上是解释模式，不代表 GraalVM 性能。
- JShell 的数字是“每次片段编译 + 执行”的调用模型成本，不是纯 fib 计算成本。
- 各引擎的输入适配不同（Java 字段、Lua 的 `CoerceJavaToLua`、JEXL 的 Map 视图、SpEL/Aviator 的 getter），是各引擎实际使用方式的差异。
- 结果依赖机器、JDK、JIT 状态和后台负载。
