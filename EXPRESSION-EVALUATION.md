# 表达式引擎横向比较（SpEL / OGNL / MVEL / Aviator / QLExpress / JEXL / JUEL）

> 日期：2026-12-04
> 主机：`192.168.2.31`（Intel Celeron J3160，4 核，7.8G 内存，Linux x86_64）
> JDK：Eclipse Adoptium 19.0.2
> 工程：`jdk19-nashorn`，与 class/function 评估共用同一个 jar
> 入口：`org.benchmark.LanguageBench`（`LANG_ENGINES` 过滤）
> 关联：[ENGINE-EVALUATION.md](./ENGINE-EVALUATION.md)（class/function 入口）、[LANGUAGE-EVALUATION.md](./LANGUAGE-EVALUATION.md)（多语言）

## 1. 口径

同一组逻辑条件，用各引擎的等价语法表达，**编译/解析一次，只测求值**：

| # | 场景 | 逻辑 |
|---|---|---|
| 1 | 算术表达式 | `a * (a + b) + 3 > 10` |
| 2 | 字符串包含 | `name.contains("eqp")` |
| 3 | 条件组合 | `prev != 5.0 && cur == 5.0` |

- 预热 10,000 次，测量 100,000 次，5 轮取中位数
- 指标为**线程 CPU 时间**（µs/op），单线程；墙钟时间见附录
- **每个引擎独立 JVM，重复 3 次，单元格取 3 次中位数**，避免引擎间 JIT/GC 相互影响
- 每轮迭代都会修改 `Input` 的字段，避免 JIT 把表达式折叠成常量
- 所有引擎都使用编译/解析后的对象，不在测量循环里重新 parse
- 按各引擎的常规预编译用法传入上下文/根对象：
  - SpEL 复用 `StandardEvaluationContext`，JEXL 复用 `MapContext`，Aviator 复用 environment Map
  - OGNL 使用 `Ognl.getValue(tree, root)`，MVEL 使用 `MVEL.executeExpression(compiled, root)`；两者会在内部创建轻量的根解析器，这是其标准 API 的常规成本，不是重复 parse
- 表达式引擎不支持 `fib(20)`，该列为空
- 主机同时运行其他服务（测量时 load average 约 9），单次运行波动较大；上面“独立 JVM + 3 次中位数”是官方口径

版本：SpEL 6.2.6、OGNL 3.4.3、MVEL 2.5.2.Final、Aviator 5.4.3、QLExpress 3.3.4、JEXL 3.4.0、JUEL 2.2.7。

## 2. 实测结果（100k 轮 / 5 轮中位数 / 3 次独立运行）

| 引擎 | 算术表达式 (µs/op) | 字符串包含 (µs/op) | 条件组合 (µs/op) | 三场景均值 | 相对 MVEL |
|---|---:|---:|---:|---:|---:|
| **MVEL 2.5.2** | **0.474** | **0.210** | **0.260** | **0.315** | 1.0x |
| **Aviator 5.4.3** | 1.334 | 0.625 | 1.334 | 1.098 | 3.5x |
| **OGNL 3.4.3** | 1.442 | 1.720 | 0.998 | 1.387 | 4.4x |
| **JEXL 3.4.0** | 4.449 | 2.101 | 2.981 | 3.178 | 10.1x |
| **SpEL 6.2.6** | 3.598 | 4.233 | 2.593 | 3.475 | 11.0x |
| **JUEL 2.2.7** | 1.601 | 8.933 | 1.005 | 3.846 | 12.2x |
| **QLExpress 3.3.4** | 5.398 | 3.978 | 4.217 | 4.531 | 14.4x |

首次编译 / 初始化（含类加载，一次性成本，3 次中位数）：

| 引擎 | ms |
|---|---:|
| Aviator 5.4.3 | 33.0 |
| OGNL 3.4.3 | 62.5 |
| JUEL 2.2.7 | 102.3 |
| SpEL 6.2.6 | 149.5 |
| MVEL 2.5.2 | 200.8 |
| JEXL 3.4.0 | 355.3 |
| QLExpress 3.3.4 | 374.2 |

说明：

- 首次编译时间包含类加载和引擎初始化，在已启动的 Spring Boot 进程中大部分类已加载，**不应把这个数字当成每次请求的成本**。
- MVEL 的字符串场景只有 0.210µs，是编译后直接内联 `String.contains` 的结果；数字真实，但 MVEL 的能力和风险也最高（见第 4 节）。
- SpEL 的字符串场景使用 `StandardEvaluationContext` 的方法调用，4.233µs 中包含反射方法解析成本。**生产环境不允许方法调用**，该场景只用于横向能力对比，不代表生产条件。
- 单独跑某个引擎时，数字明显低于“所有引擎在同一个 JVM 里连续跑”的结果（后者常见 1.3~1.5 倍波动）。这是 JIT 编译队列、GC 和主机负载共同造成的，横向排名以独立运行为准。

### 2.1 SpEL 生产形态

上面的 SpEL 数字是 `StandardEvaluationContext` 的纯求值。FDC 实际使用
`SimpleEvaluationContext.forReadOnlyDataBinding()` + `MapIndexAccessor`，并且每次求值都会绑定变量。
同一台机器上的补充探针（`org.benchmark.SpelProdProbe`，10k 预热 / 100k 测量 / 5 轮中位数 / 3 次独立运行）：

| 场景 | 复用上下文 + 重新绑定 | 每次新建上下文 + 重新绑定 |
|---|---:|---:|
| 算术表达式 `#vars['a'] * (#vars['a'] + #vars['b']) + 3 > 10` | 6.472 µs | 7.101 µs |
| 条件组合 `#vars['prev'] != 5.0 and #vars['cur'] == 5.0` | 4.674 µs | 5.295 µs |

结论：

1. **新建 `SimpleEvaluationContext` 约 0.6µs**（两种方式差异稳定在 0.6µs 左右），不是主要成本。
2. 生产形态比纯 bean 属性求值慢约 **2 倍**，主要来自 **Map 索引访问 + 每次绑定变量**。
3. 即使按生产形态，单次也在 **5.3~7.1µs**（Celeron J3160），仍低于 10µs；对每条 trace 的少量条件判断可以接受。

## 3. 分场景解读

1. **算术表达式**：MVEL 0.47µs 明显领先；Aviator、OGNL 约 1.3~1.4µs；JUEL 1.60µs；SpEL 3.60µs；JEXL 4.45µs；QLExpress 5.40µs。
2. **字符串包含**：MVEL 0.21µs 是 JIT 内联后的结果；Aviator 0.63µs；OGNL/JEXL 1.7~2.1µs；QLExpress 3.98µs；SpEL 4.23µs；JUEL 8.93µs，反射方法调用是主因。
3. **条件组合**：MVEL 0.26µs；OGNL/JUEL 约 1.0µs；Aviator 1.33µs；SpEL 2.59µs；JEXL 2.98µs；QLExpress 4.22µs。
4. **稳定性**：MVEL 始终第一；Aviator/OGNL 稳定在第二梯队；JEXL/SpEL/JUEL 互有胜负（JUEL 的字符串场景明显拖后腿）；QLExpress 最慢。差异不是某一组表达式的偶然结果。

## 4. 能力与安全边界

性能不是唯一维度。报警条件是**用户可配置**的，必须优先考虑表达式能否被安全地限制。

| 引擎 | 能力 | 默认安全边界 | 适合场景 |
|---|---|---|---|
| **SpEL 6.2.6** | 属性/索引/比较/逻辑/方法/类型引用 | `SimpleEvaluationContext` 可关闭方法、构造器、Bean、类型引用；配合 AST 节点禁用 + 变量白名单后边界清晰 | **FDC 报警条件首选**：已有实现、Spring 原生、可审计 |
| **OGNL 3.4.3** | 强大的对象导航、方法/静态方法/构造器 | 默认能力很强，必须自定义 `MemberAccess` 做类/方法白名单；历史上是 Struts2 RCE 的常见入口 | 仅可信配置；不建议直接暴露给用户 |
| **MVEL 2.5.2** | 编译表达式、方法调用、对象创建、动态类型 | 默认没有沙箱；`MVEL.eval/compileExpression` 能执行任意 Java 调用 | 仅可信代码/内部规则；不建议用户输入 |
| **Aviator 5.4.3** | 表达式、函数、集合操作、方法调用 | 可通过不暴露危险对象/函数来收紧，但不是开箱即用的沙箱 | 性能敏感的表达式；需要白名单 |
| **QLExpress 3.3.4** | 表达式 + 语句/流程控制/自定义函数 | 提供沙箱模式、风险方法/构造器开关和黑名单，但默认能力强、体量大 | 复杂业务规则；对简单报警条件偏重 |
| **JEXL 3.4.0** | 表达式、方法调用、集合 | 3.2+ 提供 `JexlPermissions`，可限制类/构造器/字段/方法访问；仍需按场景收紧 | 需要 Apache 生态、比 SpEL 轻量的场景 |
| **JUEL 2.2.7** | Jakarta EL 规范表达式 | 规范实现，无专门沙箱；方法调用成本高 | JSP/EL 兼容场景；不适合高频热路径 |

关键结论：

- **MVEL/OGNL 的性能优势不能抵消 RCE 风险**。如果表达式由用户配置，默认配置下不应直接使用。
- **SpEL 的优势是“可收紧”**：`SimpleEvaluationContext` 去掉方法/类型/构造器/Bean，现有实现还做了长度限制、禁用 `T(`/`new `/`@`、AST 节点禁用和变量白名单。
- **Aviator/JEXL 是性能上的备选**，但需要自己补白名单和审计；QLExpress 更适合复杂规则，不是简单条件的首选。

## 5. 对 FDC 报警选型的建议

1. **默认继续用 SpEL**，但只走 `SimpleEvaluationContext` + AST 白名单，不暴露 `StandardEvaluationContext`。
   - 生产形态 **5.3~7.1µs/次**（Celeron J3160），对每条 trace 的少量规则可以接受。
   - 已有 `SpelAlarmExpressionEvaluator`、解析缓存、校验接口，切换引擎的收益不足以抵消改造和安全评审成本。

2. **能用结构化条件就不用表达式**。
   - 阈值、区间、AND/OR 组合、X-of-Y 窗口由 `AlarmConditionEvaluator` 直接判断，无 parse、无反射、无沙箱问题。
   - SpEL 只用于结构化条件表达不了的复杂逻辑。

3. **性能真成为瓶颈时，优先评估 Aviator 或 JEXL**，而不是 MVEL/OGNL。
   - Aviator 三场景均值 **1.10µs**，约比生产形态 SpEL 快 5~7 倍；JEXL **3.18µs**，接近纯 SpEL、低于生产形态 SpEL，且有权限模型。
   - 用 `AlarmExpressionEvaluator` 接口做可替换实现，保持配置/校验/审计不变。
   - 替换前先用实际规则集复测：当前微基准只代表单条简单表达式，真实规则的数量、变量数、Map 访问比例都会影响结果。

4. **不要因为 MVEL 快 11 倍就选 MVEL**。
   - 报警条件是用户输入，MVEL 默认能调用任意 Java 方法/构造器；要做安全沙箱，成本远高于 11 倍求值差异。
   - 当前生产形态单次 5~7µs，在整条链路（Redis Lua、Mongo 落库、通知）里占比很小；按 `规则数 × trace 率 × 7µs` 估算，例如 10 条规则 × 1000 trace/s ≈ 7% 单核，只有规则数/trace 率非常高时才需要重新评估。

## 6. 复现

```bash
# 构建
mvn -f jdk19-nashorn/pom.xml clean package -Dmaven.test.skip=true

# 只跑 7 个表达式引擎（100k 轮 / 5 轮中位数）
LANG_ENGINES=spel,ognl,mvel,aviator,qlexpress,jexl,juel \
  SKIP_ENGINE=1 SKIP_MATRIX=1 \
  java -jar jdk19-nashorn/target/jdk19-bench.jar

# 单引擎独立运行（推荐）
LANG_ENGINES=spel SKIP_ENGINE=1 SKIP_MATRIX=1 \
  java -jar jdk19-nashorn/target/jdk19-bench.jar

# SpEL 生产形态探针
java -cp jdk19-nashorn/target/jdk19-bench.jar org.benchmark.SpelProdProbe
```

Docker（远程 192.168.2.31）：

```bash
docker build -f Dockerfile-jdk19-fast -t bench-fast .
docker run --rm --cpuset-cpus=3 \
  -e LANG_ENGINES=spel \
  -e SKIP_ENGINE=1 -e SKIP_MATRIX=1 \
  bench-fast
docker run --rm --entrypoint java bench-fast \
  -cp /benchmark.jar org.benchmark.SpelProdProbe
```

## 附录：墙钟时间（µs/op，3 次中位数）

| 引擎 | 算术表达式 | 字符串包含 | 条件组合 |
|---|---:|---:|---:|
| MVEL 2.5.2 | 0.585 | 0.389 | 0.529 |
| Aviator 5.4.3 | 2.722 | 1.284 | 2.726 |
| OGNL 3.4.3 | 3.032 | 3.583 | 1.232 |
| JEXL 3.4.0 | 4.914 | 2.239 | 3.111 |
| SpEL 6.2.6 | 6.995 | 4.480 | 2.960 |
| JUEL 2.2.7 | 2.216 | 9.937 | 1.033 |
| QLExpress 3.3.4 | 7.108 | 4.123 | 4.410 |

墙钟包含主机调度和 GC 噪声；选型以 CPU 时间表为准。