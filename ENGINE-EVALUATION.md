# Java 脚本引擎评估（JDK 19）

> 日期：2026-12-04
> 主机：`192.168.2.31`（Intel Celeron J3160，4 核，7.8G 内存，Linux）
> 镜像：构建 `maven:3.9.0-eclipse-temurin-19`，运行 `openjdk:19-ea-19-jdk-slim`
> JDK：Eclipse Adoptium 19.0.2
> 工程：`jdk19-nashorn`，旧 benchmark、引擎评估、表达式引擎合并为同一个 jar
> 扩展：多语言 / fib / Java / JShell 基准见 [LANGUAGE-EVALUATION.md](./LANGUAGE-EVALUATION.md)
> 表达式引擎详细报告：SpEL / OGNL / MVEL / Aviator / QLExpress / JEXL / JUEL 见 [EXPRESSION-EVALUATION.md](./EXPRESSION-EVALUATION.md)
> **最终候选四选一（VID Map）**：MVEL 1.165µs、Aviator 1.559µs、QLExpress 2.581µs、SpEL 5.202µs，见 4.2

> **最终选型（2026-12-04）**
> - **Event activation / Alarm trigger 表达式：SpEL**。同一套 `SimpleEvaluationContext` + AST 白名单，5.2µs/条件；Aviator 仅作为性能备选（需白名单）。
> - **用户 class 脚本：liquor**。完整 Java class，1.6µs，`DynamicCompiler` 返回 `Class<?>`，能复用 `executeActionlet`；java-scriptengine 不选（11.6µs，`CompiledScript` 不暴露 `Class`）。
> - **前提**：liquor 需要 JDK 运行时；JRE 下用 Groovy 兜底。

## 1. 验证口径

本轮需求确认：

1. **函数形式是硬需求**：用户需要写“接收参数、返回结果”的函数。
2. **允许 class 包装**：不要求语言原生支持顶层函数；把函数写成类方法即可，例如
   `public class Fibonacci { public int execute(int n) { ... } }`，编译一次后反射调用。

因此，评估口径从“是否支持顶层函数”改为：

- **原生函数形式**：语言本身支持 `def fibonacci(n)` / `function fibonacci(n)` / 片段方法。
- **class 包装函数形式**：把函数写成类方法，编译一次后反复调用；这是 Java 语法引擎的评估方式。
- **重点**：包装后的**单次调用性能、编译/初始化成本、API 约束、维护性**，而不是语法是否原生支持函数。

基准细节：

- fib(10) **100,000 轮**、fib(20) **10,000 轮**；JShell 30/3 轮（每次 eval 重放片段，100k 不现实）
- 所有 class 形式都通过 `Method.invoke` 反射调用；Java baseline 也用反射，因此对比公平
- 基准函数为单参数 `execute(int n)`；多参数函数可用重载/数组传递，`Method.invoke` 的反射开销同量级
- 表中 `avg µs` 为单次调用耗时，越小越好；`compile ms` 为首次编译耗时
- Celeron 性能较弱，绝对值比开发机高约一个数量级；**同一台机器上的相对排名有效**
- 表达式引擎的 100k 轮 / 5 轮中位数 / 3 次独立运行口径见第 4 节

## 2. 需求符合度：函数形式优先

| 项目 | 原生函数形式 | class 包装函数形式 | 预编译 | 结论 |
|---|---|---|---|---|
| **java-scriptengine**（`ch.obermuhlner`） | ❌ Java 语法没有顶层函数 | ✅ 完整 `public class` | ✅ `Compilable` | 函数需 class 包装；100k 轮 **11.6µs** |
| **liquor**（`org.noear`） | ❌ 无顶层函数 | ✅ `DynamicCompiler` 编译完整类 | ✅ `DynamicCompiler.compile()` | class 包装最快，**1.6µs**；JSR-223 `ScriptEngine` 不是 `Compilable`，要用 compiler API |
| **sormuras java-compiler-script-engine** | ❌ | ⚠️ 只支持**方法体 / 局部类**，不能声明 `public class` | ✅ `Compilable` | **2.2µs**，很快；但项目 2019 年后无更新，且不是完整顶层类 |
| **Groovy** | ✅ `def fibonacci(n)` | ✅ `GroovyClassLoader.parseClass` | ✅ 类可预编译；函数可 `GroovyShell.parse` | 唯一同时原生支持函数 + class；class **4.9µs**、function **8.7µs** |
| **Nashorn** | ✅ JS `function fibonacci(n)` | ⚠️ 仅 ES6 class（未纳入本轮类基准） | ✅ `Compilable` | JS 场景保留；100k 轮编译后 **18µs** |
| **jshell-scriptengine** | ✅ 片段里可声明方法 | ✅ 片段里可声明类 | ⚠️ `Compilable`，但每次 eval 重放整个片段 | 语法支持最好，**性能不适合高频链路**（单次 2~5.6 秒） |
| **SpEL 直接使用** | ❌ | ❌ | ✅ 表达式 parse 一次 | **不是函数引擎**；只适合报警条件表达式 |
| **spel-scriptengine** | ❌ | ❌ | ✅ `Compilable` | 只适合表达式，不适合类/函数 |

关键结论：

- **如果 class 包装可接受，函数形式不再排除 Java 语法引擎**：liquor、sormuras、Groovy、java-scriptengine 都满足。
- 真正的差异是：包装后的调用性能、编译/初始化成本、API 约束、项目维护性。
- **SpEL 不应放进函数引擎候选**；它是条件表达式引擎，见第 4 节。

## 3. 函数形式（class 包装）实测

| 引擎 | 函数写法 | 形式 | fib(10) avg µs | fib(20) avg µs | compile ms | 结论 |
|---|---|---|---:|---:|---:|---|
| java-baseline | `int fibonacci(int n)` | class 包装 | 3.8 | 141.4 | 8927 | javac 一次 + 反射调用，基准线 |
| liquor | `public class Fibonacci { public int execute(int n) }` | class 包装 | **1.6** | 139.6 | 852 | `DynamicCompiler` 编译完整类，最快 |
| sormuras | 方法体 / 局部类 | class 包装（局部类） | **2.2** | 149.2 | 863 / 764 | 最快脚本引擎，但只能方法体/局部类，且已停更 |
| Groovy | `class Fibonacci { int execute(int n) }` | class 包装 | 4.9 | 584.4 | 4202 | `GroovyClassLoader` + 反射；JIT 后接近 Java |
| Groovy | `def fibonacci(n)` | 原生函数 | 8.7 | 615.8 | 157 | `GroovyShell.parse` + `invokeMethod` |
| java-scriptengine | `public class Fibonacci { public int execute(int n) }` | class 包装 | 11.6 | 233.4 | 1368 / 873 | 接近 Java，API 简单；class 入口有约束 |
| Nashorn | `function fibonacci(n)` | 原生函数 | 18 | — | — | 旧矩阵，100k 轮热平均；fib(40) 见 3.1 |
| Nashorn | 每次新建 engine | 原生函数（冷执行） | 29,469 | — | — | 冷启动，仅作对照 |
| JShell | 片段里声明类 | class 包装 | 2,680,519 | 4,349,101 | 189 / 8 | ≈2.7s / 4.3s 每次 |
| JShell | 片段里声明方法 | 原生函数 | 5,573,314 | — | 14 | ≈5.6s 每次（30 轮） |

说明：

- 所有 class 形式都包含 `Method.invoke` 的反射开销；Java baseline 也用反射，因此对比公平。
- 100k 轮后 JIT 充分生效：Groovy class 从 500 轮的 682µs 降到 4.9µs，已接近 Java baseline；500 轮的数字不能用于选型。
- **Groovy 的 class 包装（4.9µs）比原生函数（8.7µs）更快**。如果 class 包装可接受，Groovy 优先用 class 形式，而不是 `GroovyShell` 函数形式。
- **liquor 是完整 class + 最快调用（1.6µs）**；但 JSR-223 的 `ScriptEngine` 不是 `Compilable`，必须用 `DynamicCompiler` API。
- **sormuras 2.2µs** 的前提是接受“方法体/局部类”；如果要求 `public class` 顶层类，则不满足。
- **java-scriptengine 11.6µs**，API 最简单；如果走 `ScriptEngine` 的 `eval` 入口，需要无参方法 / `Supplier` / `Runnable` 或构造策略；用反射直接调用 `execute(int)` 不受此限。
- JShell 的数字来自 JSR-223 的 `CompiledScript.eval`：每次 eval 会重放整个片段并重新编译，导致秒级耗时；这不是 JShell 本身执行 fib 的耗时，而是该 script engine 的调用模型问题。
- **Groovy JSR-223** 的 compiled script 为 **567µs**（fib10），比 `GroovyClassLoader` 慢约 100 倍；本报告的函数形式候选使用 `GroovyClassLoader` / `GroovyShell`，不用 JSR-223。
- fib(20) 为 10,000 轮（JShell 3 轮）；JIT/GC 仍有波动，数值用于量级比较。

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

## 4. SpEL 与表达式引擎性能对比

报警条件默认用 SpEL。为了判断是否值得换引擎，同一台机器上比较 7 个常见表达式引擎。
口径：编译/解析一次，预热 10,000 次，测量 100,000 次，5 轮中位数；**每个引擎独立 JVM，重复 3 次取中位数**；线程 CPU 时间，单线程。

| 引擎 | 算术表达式 (µs/op) | 字符串包含 (µs/op) | 条件组合 (µs/op) | 三场景均值 | 相对 MVEL |
|---|---:|---:|---:|---:|---:|
| **MVEL 2.5.2** | **0.474** | **0.210** | **0.260** | **0.315** | 1.0x |
| **Aviator 5.4.3** | 1.334 | 0.625 | 1.334 | 1.098 | 3.5x |
| **OGNL 3.4.3** | 1.442 | 1.720 | 0.998 | 1.387 | 4.4x |
| **JEXL 3.4.0** | 4.449 | 2.101 | 2.981 | 3.177 | 10.1x |
| **SpEL 6.2.6** | 3.598 | 4.233 | 2.593 | 3.475 | 11.0x |
| **JUEL 2.2.7** | 1.601 | 8.933 | 1.005 | 3.846 | 12.2x |
| **QLExpress 3.3.4** | 5.398 | 3.978 | 4.217 | 4.531 | 14.4x |

### 4.1 SpEL 生产形态

上面的 SpEL 数字是 `StandardEvaluationContext` 的纯求值。FDC 实际使用
`SimpleEvaluationContext.forReadOnlyDataBinding()` + `MapIndexAccessor`，并且每次求值都会绑定变量。
补充探针（10k 预热 / 100k 测量 / 5 轮中位数 / 3 次独立运行）：

| 场景 | 复用上下文 + 重新绑定 | 每次新建上下文 + 重新绑定 |
|---|---:|---:|
| 算术表达式 `#vars['a'] * (#vars['a'] + #vars['b']) + 3 > 10` | 6.472 µs | 7.101 µs |
| 条件组合 `#vars['prev'] != 5.0 and #vars['cur'] == 5.0` | 4.674 µs | 5.295 µs |

结论：

1. **新建 `SimpleEvaluationContext` 约 0.6µs**，不是主要成本；主要成本是 **Map 索引访问 + 每次绑定变量**。
2. 生产形态比纯 bean 属性求值慢约 **2 倍**，单次 **5.3~7.1µs**（Celeron J3160），仍低于 10µs。
3. 纯求值下，MVEL 约快 **11 倍**、Aviator 约快 **3.2 倍**、OGNL 约快 **2.5 倍**；JEXL 与 SpEL 接近；JUEL/QLExpress 更慢。
4. 按生产形态，Aviator 约快 **4.8~6.5 倍**，JEXL 约快 **1.7~2.2 倍**。

### 4.2 四选一：VID 变量表口径（最终候选）

上面的表使用 bean 属性。报警条件的真实形态是 **VID → 值 的 Map**，因此对最终候选
**SpEL / Aviator / QLExpress / MVEL** 单独测一组：

- 变量：`Map<String,Object> vars`，键 `a/b/prev/cur`，每轮修改值
- SpEL：`SimpleEvaluationContext` + `MapIndexAccessor`（生产配置），`#vars['a'] * ...`
- Aviator / QLExpress：`vars.a * (vars.a + vars.b) + 3 > 10`
- MVEL：`a * (a + b) + 3 > 10`，Map 作为 root
- 每个引擎独立 JVM，10 次运行，每次 5 轮中位数，再取 10 次中位数；预热 10k / 测量 100k
- 上下文/表达式只创建一次，Map 原地修改；每次 trace 构建变量表的成本不计入，四个引擎相同

| 引擎 | 算术表达式 (µs/op) | 条件组合 (µs/op) | 两场景均值 | 相对 MVEL |
|---|---:|---:|---:|---:|
| **MVEL 2.5.2** | 1.165 | **1.166** | **1.165** | 1.0x |
| **Aviator 5.4.3** | **0.980** | 2.139 | 1.559 | 1.34x |
| **QLExpress 3.3.4** | 3.013 | 2.149 | 2.581 | 2.22x |
| **SpEL 6.2.6（生产形态）** | 6.159 | 4.245 | 5.202 | 4.47x |

关键变化：

1. **MVEL 的优势被 Map 访问抹平**：bean 属性口径 MVEL 0.315µs、Aviator 1.098µs（3.5x）；VID Map 口径 MVEL 1.165µs、Aviator 1.559µs（**1.34x**）。
2. **QLExpress 反超 SpEL**：bean 属性口径 QLExpress 4.531µs、SpEL 3.475µs；VID Map 口径 QLExpress 2.581µs、SpEL 5.202µs。QLExpress 的 Map 访问更便宜，SpEL 的 `MapIndexAccessor` + `SimpleEvaluationContext` 成本更高。
3. **Aviator 算术场景最快**（0.980µs），但条件场景波动较大（0.855~3.35µs，中位数 2.139µs）；MVEL 两个场景都稳定在 1.16µs 左右。
4. **SpEL 在真实 VID Map 下最慢**（5.202µs），但仍低于 10µs；如果规则数/调用频率不高，性能可以接受。

### 4.3 安全边界与选型含义

| 引擎 | 默认安全边界 | 适合场景 |
|---|---|---|
| **SpEL 6.2.6** | `SimpleEvaluationContext` 可关闭方法、构造器、Bean、类型引用；配合 AST 节点禁用 + 变量白名单 | **FDC 报警条件首选**；已有实现、Spring 原生、可审计 |
| **OGNL 3.4.3** | 默认能力很强，必须自定义 `MemberAccess` 做类/方法白名单；历史上是 Struts2 RCE 的常见入口 | 仅可信配置；不建议直接暴露给用户 |
| **MVEL 2.5.2** | 默认没有沙箱；能执行任意 Java 方法/构造器 | 仅可信代码/内部规则；不建议用户输入 |
| **Aviator 5.4.3** | 可通过不暴露危险对象/函数来收紧，但不是开箱即用的沙箱 | 性能敏感的表达式；需要白名单 |
| **QLExpress 3.3.4** | 提供沙箱模式、风险方法/构造器开关和黑名单，但默认能力强、体量大 | 复杂业务规则；对简单报警条件偏重 |
| **JEXL 3.4.0** | 3.2+ 提供 `JexlPermissions`，可限制类/构造器/字段/方法访问 | 需要 Apache 生态、比 SpEL 轻量的场景 |
| **JUEL 2.2.7** | 规范实现，无专门沙箱；方法调用成本高 | JSP/EL 兼容场景；不适合高频热路径 |

**结论**：

- **MVEL/OGNL 的性能优势不能抵消 RCE 风险**。如果表达式由用户配置，默认配置下不应直接使用。
- **SpEL 的优势是“可收紧”**：`SimpleEvaluationContext` 去掉方法/类型/构造器/Bean，现有实现还做了长度限制、禁用 `T(`/`new `/`@`、AST 节点禁用和变量白名单。
- **Aviator/JEXL 是性能上的备选**，但需要自己补白名单和审计；QLExpress 更适合复杂规则，不是简单条件的首选。
- 完整的表达式引擎口径、编译成本和墙钟数据见 [EXPRESSION-EVALUATION.md](./EXPRESSION-EVALUATION.md)。

## 5. 建议

### 5.1 函数形式（class 包装可接受）

按场景选：

1. **性能优先，且需要完整 Java 类**：**liquor** `DynamicCompiler`
   - fib(10) **1.6µs**，完整 `public class`
   - 注意 JSR-223 `ScriptEngine` 不是 `Compilable`，要用 `DynamicCompiler` API

2. **同时需要原生函数和 class**：**Groovy**
   - class 包装 **4.9µs**、原生函数 **8.7µs**
   - 如果 class 包装可接受，优先 class 形式，比 `GroovyShell` 函数快约 1.8 倍

3. **API 最简单 / 已有 JSR-223 集成**：**java-scriptengine**
   - class 包装 **11.6µs**，`Compilable`
   - 走 `eval` 入口时注意无参方法 / `Supplier` / `Runnable` 约束

4. **接受方法体 / 局部类**：**sormuras**
   - **2.2µs**，很快；但项目 2019 年后无更新，且不能声明 `public class` 顶层类

5. **JS 生态**：**Nashorn**
   - 100k 轮 **18µs**，继续保留

6. **不建议**：JShell script engine 用于每 trace / 每次事件的热路径；单次 2~5.6 秒。

### 5.2 报警条件

**默认继续用 SpEL**，但只走 `SimpleEvaluationContext` + AST 白名单，不暴露 `StandardEvaluationContext`。

- SpEL 的 VID Map 生产形态 **5.202µs**；包含每次新建上下文 + 绑定变量时 **5.3~7.1µs**（Celeron J3160），对每条 trace 的少量规则可以接受
- 四选一：MVEL **1.165µs**、Aviator **1.559µs**、QLExpress **2.581µs**、SpEL **5.202µs**
- **如果报警条件对用户开放配置**：SpEL 或 QLExpress（沙箱）；Aviator 需要严格白名单；**MVEL 不建议**，默认能执行任意 Java 方法/构造器
- **如果表达式只由可信工程师编写**：Aviator 是更好的平衡（速度接近 MVEL、风险更低）；MVEL 仅在有隔离和审计时考虑
- 能用结构化条件就不用表达式；SpEL 只用于结构化条件表达不了的复杂逻辑

### 5.3 选型矩阵

| 场景 | 推荐 | 理由 |
|---|---|---|
| 用户函数 + 完整 Java 类 + 性能优先 | **liquor** | 1.6µs，完整 class |
| 用户函数 + 原生函数 + class 都要 | **Groovy** | 4.9/8.7µs，唯一同时支持 |
| 简单 JSR-223 API | **java-scriptengine** | 11.6µs，`Compilable` |
| 方法体 / 局部类即可 | **sormuras** | 2.2µs，但停更 |
| JS 生态 | **Nashorn** | 18µs |
| 报警条件 / 用户可配置 | **SpEL** | 5.2~7.1µs，安全可审计 |
| 报警条件 / 性能优先 + 可信作者 | **Aviator** | 1.56µs，需白名单 |
| 报警条件 / 沙箱 + 复杂规则 | **QLExpress** | 2.58µs，沙箱模式/风险方法开关 |
| 报警条件 / 仅可信内部 | **MVEL**（谨慎） | 1.17µs，最快但无沙箱 |
| 高频热路径 | 不要用 **JShell** | 单次 2~5.6 秒 |

## 6. 现有 Actionlet 契约的 Java 接入评估

### 6.1 现有契约

`ICodeStorageServiceImpl.executeActionlet(function, script, data)` 的链路是：

1. `IScriptCacheService.getScriptInstance(script)`：`GroovyShell.parseClass` 编译一次，Guava 缓存 `Class<?>`（max 1000，10 分钟），每次 `newInstance()`。
2. `executeActionletInstance`：
   - 通过 `GenericTypeUtils` 解析 `GroovyActionletExecutor<Request, Response>` 的泛型；
   - `function` 为空或 `execute`：JSON 转 `Request`，调 `execute`，结果转 `Response`；
   - 否则 `executeByName` 反射找同名 public 方法，`method.invoke(instance, data)`。
3. 脚本是**实现 `GroovyActionletExecutor` 的类**，不是单个表达式。

### 6.2 能否用 Java 这样接入？

**可以，但只有 liquor 是「直接替换」；表达式引擎不能直接实现这个契约。**

| 引擎 | 能否直接接入 | 接入方式 | 结论 |
|---|---|---|---|
| **Groovy** | ✅ 现有 | `GroovyShell.parseClass` → `Class<?>` → `newInstance` | 无需改；当前实现 |
| **liquor** | ✅ **直接** | `DynamicCompiler` → `Class<?>` → `newInstance` → `execute`/方法 | **Java 语法替代的首选**；需 JDK |
| **java-scriptengine** | ⚠️ 部分 | `CompiledScript` 不暴露 `Class<?>`；named/data args 不支持 | 只能 no-arg `execute`/`Supplier`/`Runnable`；要改缓存 API |
| **sormuras** | ⚠️ 部分 | 只能方法体/局部类；缓存 `CompiledScript` 每次 eval | 不推荐；项目停更 |
| **JShell** | ❌ | 每次 eval 重放片段 | 秒级，不适合热路径 |
| **SpEL** | ❌ | 表达式引擎；需适配器 | 适合报警条件，不适合类/函数 |
| **Aviator** | ❌ | 表达式/函数引擎；需适配器 | 适合条件；需白名单 |
| **QLExpress** | ⚠️ 部分 | 可定义函数/按名执行；数据模型是 Context | 需单独 API；有沙箱；体量大 |
| **MVEL** | ❌ | 表达式/函数引擎；需适配器 | 无沙箱；仅可信配置 |

### 6.3 liquor 接入方案（保持现有 `executeActionlet` 签名）

```java
public final class JavaScriptCacheService {

    private static final LoadingCache<String, Class<?>> CACHE = CacheBuilder.newBuilder()
        .maximumSize(1000)
        .expireAfterAccess(10, TimeUnit.MINUTES)
        .build(new CacheLoader<>() {
            @Override
            public Class<?> load(String script) throws Exception {
                DynamicCompiler compiler = new DynamicCompiler(
                    JavaScriptCacheService.class.getClassLoader());
                compiler.addSource("Actionlet", script); // 固定 public class 名
                compiler.compile();
                if (!compiler.getErrors().isEmpty()) {
                    throw new IllegalArgumentException(String.join("\n", compiler.getErrors()));
                }
                return compiler.getClassLoader().loadClass("Actionlet");
            }
        });

    public static <T> T getScriptInstance(String script) {
        try {
            return (T) CACHE.get(script).getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("执行脚本失败：" + e.getMessage(), e);
        }
    }
}
```

脚本契约：

```java
import cc.cczn.matrix.data.datamodel.GroovyActionletExecutor;
import java.util.Map;

public class Actionlet implements GroovyActionletExecutor<Map<String, Object>, Object> {
    @Override
    public Object execute(Map<String, Object> request) {
        return request.get("vid");
    }
}
```

调用方保持原样：

```java
public static Object executeActionlet(String function, String script, Object data) throws Exception {
    GroovyActionletExecutor actionlet = JavaScriptCacheService.getScriptInstance(script);
    return executeActionletInstance(actionlet, function, data);
}
```

具名函数：

```java
public Object handle(Map<String, Object> request) {
    return request.get("vid");
}
```

必须注意：

1. **JDK 运行时**：`DynamicCompiler` 依赖 `javax.tools.JavaCompiler`，生产必须是 JDK，不能是 JRE；先检查 `ToolProvider.getSystemJavaCompiler() != null`。Groovy 不需要 javac。
2. **固定类名/包名**：liquor 的 `addSource` 需要 public 类名；约定脚本写 `public class Actionlet`。如果脚本声明了 `package`，`loadClass` 要用全限定名；现有 Groovy 脚本若类名任意，需要重命名或解析源码。
3. **具名方法的类型转换**：`executeByName` 目前把 `data` 原样传给 `method.invoke`；方法参数是 `Map`/`Object` 没问题，是具体 DTO 会 `IllegalArgumentException`。建议补：
   ```java
   if (method.getParameterCount() != 1) {
       throw new IllegalArgumentException("只支持单参数函数：" + method);
   }
   Class<?> paramType = method.getParameterTypes()[0];
   Object arg = JsonUtil.parseString(JsonUtil.toJsonString(data), paramType);
   return method.invoke(actionletExecutor, arg);
   ```
   或者统一走 `execute` 路径（已有 JSON 转换）；基本类型参数、重载方法需要额外处理。
4. **泛型必须具体**：Java 类要声明 `implements GroovyActionletExecutor<Request, Response>`；raw 接口会退化成 `Object.class`，JSON 转出来是 Map，可能 `ClassCastException`，而现有 fallback 仍可能失败。
5. **类加载器与缓存**：每个脚本一个 `DynamicCompiler`/`DynamicClassLoader`，固定类名不会冲突；缓存 `Class<?>` 时注意 metaspace，1000 条/10 分钟 TTL 要压测。首次编译有延迟（liquor 约 852ms，Groovy 约 4.2s，Celeron 实测），建议保存时预编译或预热。
6. **安全**：动态编译 Java 就是任意代码执行，没有沙箱；与 Groovy 一样需要人工 review，不能暴露给不可信用户。要沙箱就用 SpEL/Aviator/QLExpress 的受限表达式，不要用 Java 类。
7. **构造器与注入**：`newInstance()` 要求 public 无参构造；脚本内不能用 `@Autowired`，需要 Bean 时用 `ApplicationContextHolder.getBean`（与现有 Groovy 约束一致）。
8. **实例生命周期**：每次调用新建实例，不共享状态；如果改成缓存实例，必须保证线程安全。

### 6.4 结论

- **要保留现有 `executeActionlet(function, script, data)` 契约，把脚本换成 Java 语法**：选 **liquor**；改动集中在 `IScriptCacheService`，`executeActionletInstance`/`executeByName` 可复用。
- **要报警条件表达式**：不要把 SpEL/Aviator/QLExpress/MVEL 硬塞进 actionlet；它们不是类/函数引擎，应走 `AlarmExpressionEvaluator` 的表达式路径。
- **运行时是 JRE**：liquor 不可用，Groovy 是唯一无需 javac 的选择；先确认生产镜像。
- **安全优先**：Java/Groovy 都是任意代码执行；应使用受限表达式引擎，而不是动态编译 Java。

## 7. 合并结论


- 旧 benchmark 可以合并：`jdk19-nashorn` 同一个 jar 同时跑旧矩阵（Nashorn、Groovy）、新引擎评估和表达式引擎。
- 已删除 `jdk17-nashorn`、`jdk8-nashorn` 和对应 Dockerfile，仅保留 JDK19；Nashorn 仍保留。
- `Dockerfile-jdk19` 使用 `maven:3.9.0-eclipse-temurin-19` 构建、`openjdk:19-ea-19-jdk-slim` 运行。
- 远程 Maven 下载过慢，额外提供 `Dockerfile-jdk19-fast`：本地构建好的 jar 直接进镜像，镜像仍基于 `maven:3.9.0-eclipse-temurin-19`。
- 表达式引擎（SpEL/OGNL/MVEL/Aviator/QLExpress/JEXL/JUEL）已合并进同一个 jar，入口 `org.benchmark.LanguageBench`，用 `LANG_ENGINES` 过滤。

## 8. 复现

```bash
# 本地构建（JDK19）
mvn -f jdk19-nashorn/pom.xml clean package -DskipTests

# 只跑 SpEL（EngineBench 的报警条件示例）
docker run --rm -e BENCH_ONLY=spel -e SKIP_LANGUAGE_BENCH=1 -e SKIP_MATRIX=1 bench-fast

# 只跑旧矩阵（Nashorn / Groovy）
docker run --rm -e SKIP_ENGINE=1 -e SKIP_LANGUAGE_BENCH=1 -e MAX_SECOND=10 -e MAX_ROUND=500 bench-fast

# 只跑 7 个表达式引擎（100k 轮 / 5 轮中位数）
docker run --rm \
  -e LANG_ENGINES=spel,ognl,mvel,aviator,qlexpress,jexl,juel \
  -e SKIP_ENGINE=1 -e SKIP_MATRIX=1 \
  bench-fast

# 单引擎独立运行（推荐）
docker run --rm --cpuset-cpus=3 \
  -e LANG_ENGINES=spel -e SKIP_ENGINE=1 -e SKIP_MATRIX=1 \
  bench-fast

# SpEL 生产形态探针
docker run --rm --entrypoint java bench-fast \
  -cp /benchmark.jar org.benchmark.SpelProdProbe

# 全量
docker run --rm -e MAX_SECOND=20 -e MAX_ROUND=2000 \
  -e BENCH_ROUNDS_SMALL=500 -e BENCH_ROUNDS_LARGE=20 bench-fast
```
