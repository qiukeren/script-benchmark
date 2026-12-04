package org.benchmark;

import jdk.jshell.JShell;
import jdk.jshell.SnippetEvent;
import org.noear.liquor.DynamicCompiler;
import de.odysseus.el.ExpressionFactoryImpl;
import de.odysseus.el.util.SimpleContext;
import ognl.Ognl;
import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlEngine;
import org.apache.commons.jexl3.JexlExpression;
import org.apache.commons.jexl3.MapContext;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.JsePlatform;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import com.googlecode.aviator.AviatorEvaluator;
import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import com.ql.util.express.InstructionSet;
import org.mvel2.MVEL;
import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import groovy.lang.Script;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.SimpleBindings;
import javax.script.SimpleScriptContext;

/**
 * 多语言 / 多表达式引擎基准。
 *
 * <p>同一组语义在 8 个引擎上执行：算术表达式、字符串包含、条件组合。每个引擎只编译一次，
 * 绑定/上下文复用，预热后测 100,000 次，重复 5 轮取中位数；循环内不做 JSON、不打日志、
 * 不创建业务对象。</p>
 */
public final class LanguageBench {

    private static final int WARMUP_ITERATIONS = 10_000;
    private static final int MEASURE_ITERATIONS = 100_000;
    private static final int ROUNDS = 5;

    private static final double A = 2.0;
    private static final double B = 3.0;
    private static final String NAME = "eqp-01";
    private static final String NAME_ALT = "chamber-A";
    private static final double PREV = 4.0;
    private static final double CUR = 5.0;

    private static final int FIB_WORKLOAD = 3;
    private static final int FIB_N = 20;
    private static final int FIB_RESULT = 6765;
    private static final int FIB_WARMUP_ITERATIONS = 300;
    private static final int FIB_MEASURE_ITERATIONS = 2_000;

    private static final String[] WORKLOAD_NAMES = {"算术表达式", "字符串包含", "条件组合", "fib(20) 递归"};
    private static final String[] WORKLOAD_DETAIL = {
        "input.a * (input.a + input.b) + 3 > 10",
        "name 包含 \"eqp\"",
        "(input.prev != 5.0 && input.cur == 5.0)",
        "递归 fib(20) = 6765",
    };

    private static volatile long sink;

    /** 每个场景共用的可变输入；每轮 eval 前改字段，避免 JIT 把常量折叠掉。 */
    public static final class Input {
        public double a = A;
        public double b = B;
        public double prev = PREV;
        public double cur = CUR;
        public String name = NAME;

        public double getA() {
            return a;
        }

        public double getB() {
            return b;
        }

        public double getPrev() {
            return prev;
        }

        public double getCur() {
            return cur;
        }

        public String getName() {
            return name;
        }
    }

    /** 动态编译 Java 用例实现的公共接口。 */
    public interface BenchCase {
        boolean arithmetic(double a, double b);

        boolean contains(String name);

        boolean condition(double prev, double cur);

        int fib(int n);
    }

    private static final String DYNAMIC_SOURCE = """
        public class DynamicBench implements org.benchmark.LanguageBench.BenchCase {
            public boolean arithmetic(double a, double b) {
                return a * (a + b) + 3 > 10;
            }

            public boolean contains(String name) {
                return name.indexOf("eqp") >= 0;
            }

            public boolean condition(double prev, double cur) {
                return prev != 5.0 && cur == 5.0;
            }

            public int fib(int n) {
                return n < 2 ? n : fib(n - 1) + fib(n - 2);
            }
        }
        """;

    private interface Adapter extends AutoCloseable {
        String name();

        void prepare(Input input) throws Exception;

        Object eval(int workload) throws Exception;

        default boolean supports(int workload) {
            return true;
        }

        default int warmupIterations(int workload) {
            return workload == FIB_WORKLOAD ? FIB_WARMUP_ITERATIONS : WARMUP_ITERATIONS;
        }

        default int measureIterations(int workload) {
            return workload == FIB_WORKLOAD ? FIB_MEASURE_ITERATIONS : MEASURE_ITERATIONS;
        }

        @Override
        default void close() throws Exception {
        }
    }

    public static void run() throws Exception {
        List<Supplier<Adapter>> factories = List.of(
            JavaAdapter::new,
            JavacAdapter::new,
            LiquorAdapter::new,
            NashornAdapter::new,
            GraalJsAdapter::new,
            RhinoAdapter::new,
            GroovyAdapter::new,
            LuaAdapter::new,
            SpelAdapter::new,
            AviatorAdapter::new,
            JexlAdapter::new,
            OgnlAdapter::new,
            MvelAdapter::new,
            QlExpressAdapter::new,
            JuelAdapter::new,
            JShellAdapter::new
        );

        java.util.Set<String> only = java.util.Arrays.stream(
                System.getenv().getOrDefault("LANG_ENGINES", "").toLowerCase(Locale.ROOT)
                    .split(","))
            .map(String::trim).filter(s -> !s.isEmpty()).collect(java.util.stream.Collectors.toSet());

        Map<String, double[]> cpuByEngine = new LinkedHashMap<>();
        Map<String, double[]> wallByEngine = new LinkedHashMap<>();
        Map<String, Double> prepareMsByEngine = new LinkedHashMap<>();

        for (Supplier<Adapter> factory : factories) {
            Adapter adapter = factory.get();
            String name = adapter.name();
            if (!only.isEmpty() && only.stream().noneMatch(
                token -> name.toLowerCase(Locale.ROOT).contains(token))) {
                adapter.close();
                continue;
            }
            try {
                Input input = new Input();
                long prepareStart = System.nanoTime();
                adapter.prepare(input);
                prepareMsByEngine.put(name, (System.nanoTime() - prepareStart) / 1_000_000.0);
                double[][] result = measure(adapter, input);
                cpuByEngine.put(name, result[0]);
                wallByEngine.put(name, result[1]);
            } catch (Throwable error) {
                System.out.println("SKIP " + name + " -> " + error.getClass().getSimpleName()
                    + ": " + error.getMessage());
            } finally {
                adapter.close();
            }
        }

        printReport(cpuByEngine, wallByEngine, prepareMsByEngine);
    }

    public static void main(String[] args) throws Exception {
        run();
    }

    /**
     * @return [cpuUsPerOp[3], wallUsPerOp[3]]
     */
    private static double[][] measure(Adapter adapter, Input input) throws Exception {
        double[] cpuUs = new double[WORKLOAD_NAMES.length];
        double[] wallUs = new double[WORKLOAD_NAMES.length];
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        boolean cpuSupported = threadMXBean.isCurrentThreadCpuTimeSupported();

        for (int workload = 0; workload < WORKLOAD_NAMES.length; workload++) {
            if (!adapter.supports(workload)) {
                cpuUs[workload] = Double.NaN;
                wallUs[workload] = Double.NaN;
                continue;
            }

            int warmupIterations = adapter.warmupIterations(workload);
            int measureIterations = adapter.measureIterations(workload);

            reset(input);
            Object verified = adapter.eval(workload);
            if (!verify(workload, verified)) {
                throw new IllegalStateException(
                    WORKLOAD_NAMES[workload] + " returned " + verified);
            }

            reset(input);
            for (int i = 0; i < warmupIterations; i++) {
                mutate(input, i);
                sink += evalAsInt(adapter, workload);
            }

            double[] cpuRounds = new double[ROUNDS];
            double[] wallRounds = new double[ROUNDS];
            for (int round = 0; round < ROUNDS; round++) {
                long cpuStart = cpuSupported ? threadMXBean.getCurrentThreadCpuTime() : 0L;
                long start = System.nanoTime();
                int localSink = 0;
                for (int i = 0; i < measureIterations; i++) {
                    mutate(input, i);
                    localSink += evalAsInt(adapter, workload);
                }
                long elapsed = System.nanoTime() - start;
                long cpuElapsed = cpuSupported
                    ? threadMXBean.getCurrentThreadCpuTime() - cpuStart
                    : elapsed;
                sink += localSink;
                cpuRounds[round] = cpuElapsed / 1_000.0 / measureIterations;
                wallRounds[round] = elapsed / 1_000.0 / measureIterations;
            }
            cpuUs[workload] = median(cpuRounds);
            wallUs[workload] = median(wallRounds);
        }
        return new double[][]{cpuUs, wallUs};
    }

    private static void reset(Input input) {
        input.a = A;
        input.b = B;
        input.prev = PREV;
        input.cur = CUR;
        input.name = NAME;
    }

    private static void mutate(Input input, int i) {
        input.a = (i & 7) + 1;
        input.b = (i & 3) + 2;
        input.prev = (i & 3) + 3;
        input.cur = (i & 3) + 4;
        input.name = ((i & 1) == 0) ? NAME : NAME_ALT;
    }

    private static int evalAsInt(Adapter adapter, int workload) throws Exception {
        return verify(workload, adapter.eval(workload)) ? 1 : 0;
    }

    private static boolean verify(int workload, Object value) {
        if (workload == FIB_WORKLOAD) {
            return value instanceof Number number && number.intValue() == FIB_RESULT;
        }
        return Boolean.TRUE.equals(value);
    }

    private static double median(double[] values) {
        double[] copy = values.clone();
        Arrays.sort(copy);
        return copy[copy.length / 2];
    }

    private static void printReport(Map<String, double[]> cpuByEngine,
        Map<String, double[]> wallByEngine, Map<String, Double> prepareMsByEngine) {
        System.out.println();
        System.out.println("环境: " + System.getProperty("os.name") + " / "
            + System.getProperty("os.arch") + " / JDK " + System.getProperty("java.version"));
        System.out.println("口径: 前 3 场景预热 " + WARMUP_ITERATIONS + " 次/测量 "
            + MEASURE_ITERATIONS + " 次; fib 预热 " + FIB_WARMUP_ITERATIONS + " 次/测量 "
            + FIB_MEASURE_ITERATIONS + " 次; 均为 " + ROUNDS + " 轮中位数; 线程 CPU 时间; 单线程");
        System.out.println();
        System.out.println("| 引擎 | 算术表达式 (µs/op) | 字符串包含 (µs/op) | 条件组合 (µs/op) | fib(20) (µs/op) | 三场景均值 |");
        System.out.println("|---|---:|---:|---:|---:|---:|");

        cpuByEngine.entrySet().stream()
            .sorted(Comparator.comparingDouble(entry -> average(entry.getValue())))
            .forEach(entry -> {
                double[] cpu = entry.getValue();
                System.out.printf(Locale.ROOT,
                    "| %s | %.3f | %.3f | %.3f | %s | %.3f |%n",
                    entry.getKey(), cpu[0], cpu[1], cpu[2], format(cpu[3]),
                    average(cpu));
            });

        System.out.println();
        System.out.println("墙钟时间 (µs/op):");
        System.out.println("| 引擎 | 算术表达式 | 字符串包含 | 条件组合 | fib(20) |");
        System.out.println("|---|---:|---:|---:|---:|");
        wallByEngine.entrySet().stream()
            .sorted(Comparator.comparingDouble(entry -> average(entry.getValue())))
            .forEach(entry -> {
                double[] wall = entry.getValue();
                System.out.printf(Locale.ROOT, "| %s | %.3f | %.3f | %.3f | %s |%n",
                    entry.getKey(), wall[0], wall[1], wall[2], format(wall[3]));
            });

        System.out.println();
        System.out.println("首次编译 / 初始化 (ms):");
        System.out.println("| 引擎 | ms |");
        System.out.println("|---|---:|");
        prepareMsByEngine.entrySet().stream()
            .sorted(Comparator.comparingDouble(Map.Entry::getValue))
            .forEach(entry -> System.out.printf(Locale.ROOT, "| %s | %.1f |%n",
                entry.getKey(), entry.getValue()));

        System.out.println();
        System.out.println("工作负载:");
        for (int i = 0; i < WORKLOAD_NAMES.length; i++) {
            System.out.println("- " + WORKLOAD_NAMES[i] + ": " + WORKLOAD_DETAIL[i]);
        }
        System.out.println("sink=" + sink);
    }

    private static String format(double value) {
        return Double.isNaN(value) ? "—" : String.format(Locale.ROOT, "%.3f", value);
    }

    /** 只统计前 3 个通用场景，fib 单独一列。 */
    private static double average(double[] values) {
        double sum = 0;
        for (int i = 0; i < 3; i++) {
            sum += values[i];
        }
        return sum / 3;
    }

    // ---------------------------------------------------------------- Nashorn

    private static final class NashornAdapter implements Adapter {
        private CompiledScript[] scripts;
        private ScriptContext context;

        @Override
        public String name() {
            return "Nashorn 15.7 (JS)";
        }

        @Override
        public void prepare(Input input) throws Exception {
            ScriptEngine engine = new ScriptEngineManager().getEngineByName("nashorn");
            if (engine == null) {
                throw new IllegalStateException("nashorn not found");
            }
            Bindings bindings = new SimpleBindings();
            bindings.put("input", input);
            context = new SimpleScriptContext();
            context.setBindings(bindings, ScriptContext.ENGINE_SCOPE);
            engine.eval("function fib(n) { return n < 2 ? n : fib(n - 1) + fib(n - 2); }",
                context);
            scripts = new CompiledScript[]{
                ((Compilable) engine).compile("input.a * (input.a + input.b) + 3 > 10"),
                ((Compilable) engine).compile("input.name.indexOf(\"eqp\") >= 0"),
                ((Compilable) engine).compile("(input.prev != 5.0 && input.cur == 5.0)"),
                ((Compilable) engine).compile("fib(" + FIB_N + ")"),
            };
        }

        @Override
        public Object eval(int workload) throws Exception {
            return scripts[workload].eval(context);
        }
    }

    // ---------------------------------------------------------------- GraalJS

    private static final class GraalJsAdapter implements Adapter {
        private org.graalvm.polyglot.Context context;
        private org.graalvm.polyglot.Value[] scripts;

        @Override
        public String name() {
            return "GraalJS 22.0 (JS)";
        }

        @Override
        public void prepare(Input input) {
            context = org.graalvm.polyglot.Context.newBuilder("js")
                .allowHostAccess(org.graalvm.polyglot.HostAccess.ALL)
                .allowHostClassLookup(className -> false)
                .option("engine.WarnInterpreterOnly", "false")
                .build();
            context.getBindings("js").putMember("input", input);
            context.eval("js", "function fib(n) { return n < 2 ? n : fib(n - 1) + fib(n - 2); }");
            scripts = new org.graalvm.polyglot.Value[]{
                context.parse(org.graalvm.polyglot.Source.create(
                    "js", "input.a * (input.a + input.b) + 3 > 10")),
                context.parse(org.graalvm.polyglot.Source.create(
                    "js", "input.name.indexOf(\"eqp\") >= 0")),
                context.parse(org.graalvm.polyglot.Source.create(
                    "js", "(input.prev != 5.0 && input.cur == 5.0)")),
                context.parse(org.graalvm.polyglot.Source.create(
                    "js", "fib(" + FIB_N + ")")),
            };
        }

        @Override
        public Object eval(int workload) {
            org.graalvm.polyglot.Value value = scripts[workload].execute();
            return value.isBoolean() ? value.asBoolean() : value.asInt();
        }

        @Override
        public void close() {
            if (context != null) {
                context.close();
                context = null;
            }
        }
    }

    // ---------------------------------------------------------------- Rhino

    private static final class RhinoAdapter implements Adapter {
        private Context context;
        private Scriptable scope;
        private org.mozilla.javascript.Script[] scripts;

        @Override
        public String name() {
            return "Rhino 1.7.14 (JS)";
        }

        @Override
        public void prepare(Input input) throws Exception {
            context = Context.enter();
            context.setOptimizationLevel(9);
            scope = context.initStandardObjects();
            scope.put("input", scope, Context.javaToJS(input, scope));
            context.evaluateString(scope,
                "function fib(n) { return n < 2 ? n : fib(n - 1) + fib(n - 2); }",
                "fibdef", 1, null);
            scripts = new org.mozilla.javascript.Script[]{
                context.compileString("input.a * (input.a + input.b) + 3 > 10", "w0", 1, null),
                context.compileString("input.name.indexOf(\"eqp\") >= 0", "w1", 1, null),
                context.compileString("(input.prev != 5.0 && input.cur == 5.0)", "w2", 1, null),
                context.compileString("fib(" + FIB_N + ")", "w3", 1, null),
            };
        }

        @Override
        public Object eval(int workload) {
            return scripts[workload].exec(context, scope);
        }

        @Override
        public void close() {
            if (context != null) {
                Context.exit();
                context = null;
            }
        }
    }

    // ---------------------------------------------------------------- Groovy

    private static final class GroovyAdapter implements Adapter {
        private Script[] scripts;

        @Override
        public String name() {
            return "Groovy 4.0.26";
        }

        @Override
        public void prepare(Input input) throws Exception {
            GroovyShell shell = new GroovyShell(new CompilerConfiguration());
            Binding binding = new Binding();
            binding.setVariable("input", input);
            scripts = new Script[]{
                shell.parse("input.a * (input.a + input.b) + 3 > 10"),
                shell.parse("input.name.contains('eqp')"),
                shell.parse("input.prev != 5.0 && input.cur == 5.0"),
                shell.parse("def fib(int n) { n < 2 ? n : fib(n - 1) + fib(n - 2) }\n"
                    + "fib(" + FIB_N + ")"),
            };
            for (Script script : scripts) {
                script.setBinding(binding);
            }
        }

        @Override
        public Object eval(int workload) {
            return scripts[workload].run();
        }
    }

    // ---------------------------------------------------------------- LuaJ

    private static final class LuaAdapter implements Adapter {
        private LuaValue[] chunks;

        @Override
        public String name() {
            return "LuaJ 3.0.1 (Lua)";
        }

        @Override
        public void prepare(Input input) {
            Globals globals = JsePlatform.standardGlobals();
            globals.set("input", CoerceJavaToLua.coerce(input));
            globals.load("function fib(n) if n < 2 then return n end "
                + "return fib(n - 1) + fib(n - 2) end", "fibdef").call();
            chunks = new LuaValue[]{
                globals.load("return input.a * (input.a + input.b) + 3 > 10", "w0"),
                globals.load("return string.find(input.name, \"eqp\") ~= nil", "w1"),
                globals.load("return (input.prev ~= 5.0 and input.cur == 5.0)", "w2"),
                globals.load("return fib(" + FIB_N + ")", "w3"),
            };
        }

        @Override
        public Object eval(int workload) {
            LuaValue value = chunks[workload].call();
            return value.isnumber() ? value.toint() : value.toboolean();
        }
    }

    // ---------------------------------------------------------------- SpEL

    private static final class SpelAdapter implements Adapter {
        private org.springframework.expression.Expression[] expressions;
        private StandardEvaluationContext context;

        @Override
        public String name() {
            return "SpEL 6.2.6";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) {
            ExpressionParser parser = new SpelExpressionParser();
            context = new StandardEvaluationContext();
            context.setVariable("input", input);
            expressions = new org.springframework.expression.Expression[]{
                parser.parseExpression("#input.a * (#input.a + #input.b) + 3 > 10"),
                parser.parseExpression("#input.name.contains('eqp')"),
                parser.parseExpression("#input.prev != 5.0 and #input.cur == 5.0"),
            };
        }

        @Override
        public Object eval(int workload) {
            return expressions[workload].getValue(context, Boolean.class);
        }
    }

    // ---------------------------------------------------------------- Aviator

    private static final class AviatorAdapter implements Adapter {
        private com.googlecode.aviator.Expression[] expressions;
        private Map<String, Object> environment;

        @Override
        public String name() {
            return "Aviator 5.4.3";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) {
            expressions = new com.googlecode.aviator.Expression[]{
                AviatorEvaluator.compile("input.a * (input.a + input.b) + 3 > 10", true),
                AviatorEvaluator.compile("string.contains(input.name, 'eqp')", true),
                AviatorEvaluator.compile("input.prev != 5.0 && input.cur == 5.0", true),
            };
            environment = new HashMap<>();
            environment.put("input", input);
        }

        @Override
        public Object eval(int workload) {
            return expressions[workload].execute(environment);
        }
    }

    // ---------------------------------------------------------------- JEXL

    private static final class JexlAdapter implements Adapter {
        private JexlExpression[] expressions;
        private MapContext context;

        @Override
        public String name() {
            return "JEXL 3.4.0";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) {
            JexlEngine engine = new JexlBuilder().strict(false).create();
            expressions = new JexlExpression[]{
                engine.createExpression("input.a * (input.a + input.b) + 3 > 10"),
                engine.createExpression("input.name.contains('eqp')"),
                engine.createExpression("input.prev != 5.0 && input.cur == 5.0"),
            };
            // JEXL 3.4 对普通 bean 的属性内省不稳定，这里提供只读 Map 视图；
            // get() 直接读 Input 的当前字段，因此不需要在测量循环里写 Map。
            Map<String, Object> view = new java.util.AbstractMap<>() {
                @Override
                public Object get(Object key) {
                    switch (String.valueOf(key)) {
                        case "a":
                            return input.a;
                        case "b":
                            return input.b;
                        case "prev":
                            return input.prev;
                        case "cur":
                            return input.cur;
                        case "name":
                            return input.name;
                        default:
                            return null;
                    }
                }

                @Override
                public boolean containsKey(Object key) {
                    String name = String.valueOf(key);
                    return "a".equals(name) || "b".equals(name) || "prev".equals(name)
                        || "cur".equals(name) || "name".equals(name);
                }

                @Override
                public java.util.Set<Entry<String, Object>> entrySet() {
                    return java.util.Collections.emptySet();
                }
            };
            context = new MapContext();
            context.set("input", view);
        }

        @Override
        public Object eval(int workload) {
            return expressions[workload].evaluate(context);
        }
    }

    // ---------------------------------------------------------------- OGNL

    private static final class OgnlAdapter implements Adapter {
        private Object[] expressions;
        private Input input;

        @Override
        public String name() {
            return "OGNL 3.4.3";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) throws Exception {
            this.input = input;
            expressions = new Object[]{
                Ognl.parseExpression("a * (a + b) + 3 > 10"),
                Ognl.parseExpression("name.contains('eqp')"),
                Ognl.parseExpression("prev != 5.0 && cur == 5.0"),
            };
        }

        @Override
        public Object eval(int workload) throws Exception {
            return Ognl.getValue(expressions[workload], input);
        }
    }

    // ---------------------------------------------------------------- MVEL

    private static final class MvelAdapter implements Adapter {
        private java.io.Serializable[] expressions;
        private Input input;

        @Override
        public String name() {
            return "MVEL 2.5.2";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) {
            this.input = input;
            expressions = new java.io.Serializable[]{
                MVEL.compileExpression("a * (a + b) + 3 > 10"),
                MVEL.compileExpression("name.contains('eqp')"),
                MVEL.compileExpression("prev != 5.0 && cur == 5.0"),
            };
        }

        @Override
        public Object eval(int workload) {
            return MVEL.executeExpression(expressions[workload], input);
        }
    }

    // ---------------------------------------------------------------- QLExpress

    private static final class QlExpressAdapter implements Adapter {
        private ExpressRunner runner;
        private InstructionSet[] expressions;
        private DefaultContext<String, Object> context;

        @Override
        public String name() {
            return "QLExpress 3.3.4";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) throws Exception {
            runner = new ExpressRunner();
            context = new DefaultContext<>();
            context.put("input", input);
            expressions = new InstructionSet[]{
                runner.parseInstructionSet("input.a * (input.a + input.b) + 3 > 10"),
                runner.parseInstructionSet("input.name.contains('eqp')"),
                runner.parseInstructionSet("input.prev != 5.0 && input.cur == 5.0"),
            };
        }

        @Override
        public Object eval(int workload) throws Exception {
            return runner.execute(expressions[workload], context, null, true, false);
        }
    }

    // ---------------------------------------------------------------- JUEL

    private static final class JuelAdapter implements Adapter {
        private javax.el.ValueExpression[] expressions;
        private SimpleContext context;

        @Override
        public String name() {
            return "JUEL 2.2.7";
        }

        @Override
        public boolean supports(int workload) {
            return workload != FIB_WORKLOAD;
        }

        @Override
        public void prepare(Input input) {
            javax.el.ExpressionFactory factory = new ExpressionFactoryImpl();
            context = new SimpleContext();
            context.setVariable("input", factory.createValueExpression(input, Input.class));
            expressions = new javax.el.ValueExpression[]{
                factory.createValueExpression(context,
                    "${input.a * (input.a + input.b) + 3 > 10}", Boolean.class),
                factory.createValueExpression(context,
                    "${input.name.contains('eqp')}", Boolean.class),
                factory.createValueExpression(context,
                    "${input.prev != 5.0 && input.cur == 5.0}", Boolean.class),
            };
        }

        @Override
        public Object eval(int workload) {
            return expressions[workload].getValue(context);
        }
    }

    // ---------------------------------------------------------------- Java 动态编译

    private static final class JavacAdapter implements Adapter {
        private Input input;
        private BenchCase benchCase;

        @Override
        public String name() {
            return "Java 动态编译 (javac)";
        }

        @Override
        public void prepare(Input input) throws Exception {
            this.input = input;
            Path dir = Files.createTempDirectory("language-bench-javac");
            Path source = dir.resolve("DynamicBench.java");
            Files.writeString(source, DYNAMIC_SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            int code = compiler.run(null, null, null,
                "-classpath", System.getProperty("java.class.path"),
                "-d", dir.toString(), source.toString());
            if (code != 0) {
                throw new IllegalStateException("javac failed with " + code);
            }
            URLClassLoader loader = new URLClassLoader(new URL[]{dir.toUri().toURL()},
                LanguageBench.class.getClassLoader());
            Class<?> clazz = loader.loadClass("DynamicBench");
            benchCase = (BenchCase) clazz.getDeclaredConstructor().newInstance();
        }

        @Override
        public Object eval(int workload) {
            switch (workload) {
                case 0:
                    return benchCase.arithmetic(input.a, input.b);
                case 1:
                    return benchCase.contains(input.name);
                case 2:
                    return benchCase.condition(input.prev, input.cur);
                case 3:
                    return benchCase.fib(FIB_N);
                default:
                    throw new IllegalArgumentException("unknown workload " + workload);
            }
        }
    }

    private static final class LiquorAdapter implements Adapter {
        private Input input;
        private BenchCase benchCase;

        @Override
        public String name() {
            return "Liquor DynamicCompiler";
        }

        @Override
        public void prepare(Input input) throws Exception {
            this.input = input;
            DynamicCompiler compiler = new DynamicCompiler();
            compiler.addSource("DynamicBench", DYNAMIC_SOURCE);
            compiler.compile();
            Class<?> clazz = compiler.getClassLoader().loadClass("DynamicBench");
            benchCase = (BenchCase) clazz.getDeclaredConstructor().newInstance();
        }

        @Override
        public Object eval(int workload) {
            switch (workload) {
                case 0:
                    return benchCase.arithmetic(input.a, input.b);
                case 1:
                    return benchCase.contains(input.name);
                case 2:
                    return benchCase.condition(input.prev, input.cur);
                case 3:
                    return benchCase.fib(FIB_N);
                default:
                    throw new IllegalArgumentException("unknown workload " + workload);
            }
        }
    }

    // ---------------------------------------------------------------- Java 直写

    private static final class JavaAdapter implements Adapter {
        private Input input;

        @Override
        public String name() {
            return "Java 直写 (baseline)";
        }

        @Override
        public void prepare(Input input) {
            this.input = input;
        }

        @Override
        public Object eval(int workload) {
            switch (workload) {
                case 0:
                    return javaArithmetic(input);
                case 1:
                    return javaContains(input);
                case 2:
                    return javaCondition(input);
                case 3:
                    return javaFib(FIB_N);
                default:
                    throw new IllegalArgumentException("unknown workload " + workload);
            }
        }
    }

    private static boolean javaArithmetic(Input input) {
        return input.a * (input.a + input.b) + 3 > 10;
    }

    private static boolean javaContains(Input input) {
        return input.name.indexOf("eqp") >= 0;
    }

    private static boolean javaCondition(Input input) {
        return input.prev != 5.0 && input.cur == 5.0;
    }

    private static int javaFib(int n) {
        return n < 2 ? n : javaFib(n - 1) + javaFib(n - 2);
    }

    // ---------------------------------------------------------------- JShell

    private static final class JShellAdapter implements Adapter {
        private JShell jshell;
        private String[] snippets;

        @Override
        public String name() {
            return "JShell (JDK 19)";
        }

        @Override
        public void prepare(Input input) {
            jshell = JShell.builder().build();
            jshell.eval("int fib(int n) { return n < 2 ? n : fib(n - 1) + fib(n - 2); }");
            snippets = new String[]{
                "2 * (2 + 3) + 3 > 10",
                "\"eqp-01\".indexOf(\"eqp\") >= 0",
                "4.0 != 5.0 && 5.0 == 5.0",
                "fib(" + FIB_N + ")",
            };
        }

        @Override
        public Object eval(int workload) {
            List<SnippetEvent> events = jshell.eval(snippets[workload]);
            for (SnippetEvent event : events) {
                if (event.value() != null) {
                    String value = event.value();
                    if ("true".equals(value) || "false".equals(value)) {
                        return Boolean.parseBoolean(value);
                    }
                    return Integer.parseInt(value);
                }
            }
            throw new IllegalStateException("JShell produced no value for " + snippets[workload]);
        }

        @Override
        public int warmupIterations(int workload) {
            return 5;
        }

        @Override
        public int measureIterations(int workload) {
            return 20;
        }

        @Override
        public void close() {
            if (jshell != null) {
                jshell.close();
                jshell = null;
            }
        }
    }
}
