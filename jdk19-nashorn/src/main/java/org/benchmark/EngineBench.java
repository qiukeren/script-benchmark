package org.benchmark;

import groovy.lang.GroovyClassLoader;
import groovy.lang.GroovyShell;
import groovy.lang.Script;
import de.sormuras.javacompilerscriptengine.JavaCompilerScriptEngineFactory;
import org.noear.liquor.DynamicCompiler;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;

import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptEngineManager;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.IntSupplier;

/**
 * 独立引擎基准：class 形式 / 函数形式 / SpEL 表达式。
 *
 * <p>Standalone engine benchmark: class form, function form and SpEL expressions.</p>
 *
 * <p>输出格式固定为一行一个结果，便于跨 JDK 汇总：</p>
 *
 * <p>Output is one line per result so runs can be aggregated across JDKs:</p>
 * <pre>
 * RESULT|engine|form|n|compile_ms|avg_us|rounds|status
 * </pre>
 */
public class EngineBench {

    private static final int N_SMALL = 10;
    private static final int N_LARGE = 20;

    private static final int ROUNDS_SMALL = envInt("BENCH_ROUNDS_SMALL", 100_000);
    private static final int ROUNDS_LARGE = envInt("BENCH_ROUNDS_LARGE", 10_000);

    private static final String GROOVY_CLASS = """
        class Fibonacci {
            int execute(int n) {
                if (n <= 1) {
                    return n
                }
                return execute(n - 1) + execute(n - 2)
            }
        }
        """;

    private static final String GROOVY_FUNCTION = """
        def fibonacci(n) {
            if (n <= 1) {
                return n
            }
            return fibonacci(n - 1) + fibonacci(n - 2)
        }
        """;

    public static void run() {
        String only = System.getenv().getOrDefault("BENCH_ONLY", "");
        printFactories();
        if (only.isEmpty() || only.contains("groovy")) {
            runGroovyClass();
            runGroovyFunction();
        }
        if (only.isEmpty() || only.contains("java-baseline")) {
            runJavaBaseline();
        }
        if (only.isEmpty() || only.contains("liquor")) {
            runLiquor();
        }
        if (only.isEmpty() || only.contains("java-scriptengine")) {
            runJavaSourceEngine();
        }
        if (only.isEmpty() || only.contains("sormuras")) {
            runSormuras();
        }
        if (only.isEmpty() || only.contains("jshell")) {
            runJShell();
        }
        if (only.isEmpty() || only.contains("spel")) {
            runSpel();
        }
    }

    private static void printFactories() {
        System.out.println("JAVA|" + System.getProperty("java.version"));
        for (ScriptEngineFactory factory : new ScriptEngineManager().getEngineFactories()) {
            System.out.printf(Locale.ROOT, "FACTORY|%s|%s|%s|%s%n",
                factory.getEngineName(), factory.getEngineVersion(),
                factory.getLanguageName(), factory.getClass().getName());
        }
    }

    private static void runGroovyClass() {
        try {
            GroovyClassLoader loader = new GroovyClassLoader();
            long start = System.nanoTime();
            Class<?> clazz = loader.parseClass(GROOVY_CLASS);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            Method method = clazz.getMethod("execute", int.class);
            long compileNs = System.nanoTime() - start;

            for (int n : new int[]{N_SMALL, N_LARGE}) {
                int rounds = rounds(n);
                bench("groovy", "class", n, compileNs, rounds,
                    () -> invoke(method, instance, n));
            }
        } catch (Throwable e) {
            error("groovy", "class", N_SMALL, e);
        }
    }

    private static void runGroovyFunction() {
        try {
            GroovyShell shell = new GroovyShell();
            long start = System.nanoTime();
            Script script = shell.parse(GROOVY_FUNCTION);
            long compileNs = System.nanoTime() - start;

            for (int n : new int[]{N_SMALL, N_LARGE}) {
                bench("groovy", "function", n, compileNs, rounds(n),
                    () -> ((Number) script.invokeMethod("fibonacci", n)).intValue());
            }
        } catch (Throwable e) {
            error("groovy", "function", N_SMALL, e);
        }
    }

    /**
     * 纯 Java 基线：javac 编译一次 + 反射调用，给脚本引擎一个参照。
     *
     * <p>Pure Java baseline: compile once with javac and invoke reflectively, providing a
     * reference point for the script engines.</p>
     */
    private static void runJavaBaseline() {
        try {
            Path dir = Files.createTempDirectory("engine-bench");
            Path source = dir.resolve("Fibonacci.java");
            Files.writeString(source, javaClassSource());
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            long start = System.nanoTime();
            int code = compiler.run(null, null, null, "-d", dir.toString(), source.toString());
            if (code != 0) {
                throw new IllegalStateException("javac failed with " + code);
            }
            URLClassLoader loader = new URLClassLoader(new URL[]{dir.toUri().toURL()},
                EngineBench.class.getClassLoader());
            Class<?> clazz = loader.loadClass("Fibonacci");
            Object instance = clazz.getDeclaredConstructor().newInstance();
            Method method = clazz.getMethod("execute", int.class);
            long compileNs = System.nanoTime() - start;

            for (int n : new int[]{N_SMALL, N_LARGE}) {
                bench("java-baseline", "class", n, compileNs, rounds(n),
                    () -> invoke(method, instance, n));
            }
        } catch (Throwable e) {
            error("java-baseline", "class", N_SMALL, e);
        }
    }

    private static void runLiquor() {
        try {
            DynamicCompiler compiler = new DynamicCompiler();
            compiler.addSource("Fibonacci", javaClassSource());
            long start = System.nanoTime();
            compiler.compile();
            Class<?> clazz = compiler.getClassLoader().loadClass("Fibonacci");
            Object instance = clazz.getDeclaredConstructor().newInstance();
            Method method = clazz.getMethod("execute", int.class);
            long compileNs = System.nanoTime() - start;

            for (int n : new int[]{N_SMALL, N_LARGE}) {
                bench("liquor", "class", n, compileNs, rounds(n),
                    () -> invoke(method, instance, n));
            }
        } catch (Throwable e) {
            error("liquor", "class", N_SMALL, e);
            error("liquor", "class", N_LARGE, e);
        }
        // Liquor 的脚本求值把代码包在方法体内，Java 语法不支持顶层函数
        // Liquor wraps script code inside a method body; Java syntax has no top-level function
        System.out.println("RESULT|liquor|function|10|0|0|0|UNSUPPORTED: no top-level function");
    }

    private static void runJavaSourceEngine() {
        ScriptEngine engine = findEngine("java", "obermuhlner.javascript");
        if (engine == null) {
            System.out.println("RESULT|java-scriptengine|class|10|0|0|0|UNSUPPORTED: engine not found");
            return;
        }
        if (!(engine instanceof Compilable compilable)) {
            System.out.println("RESULT|java-scriptengine|class|10|0|0|0|UNSUPPORTED: not Compilable");
            return;
        }
        for (int n : new int[]{N_SMALL, N_LARGE}) {
            try {
                long start = System.nanoTime();
                CompiledScript compiled = compilable.compile(javaClassSourceNoArg(n));
                long compileNs = System.nanoTime() - start;
                bench("java-scriptengine", "class", n, compileNs, rounds(n),
                    () -> evalNumber(compiled));
            } catch (Throwable e) {
                error("java-scriptengine", "class", n, e);
            }
        }
        // 该引擎要求脚本是一个 Java 类，函数形式不支持
        // The engine requires a Java class; the function form is not supported
        System.out.println("RESULT|java-scriptengine|function|10|0|0|0|UNSUPPORTED: Java class required");
    }

    private static void runSormuras() {
        try {
            ScriptEngine engine = new JavaCompilerScriptEngineFactory().getScriptEngine();
            Compilable compilable = (Compilable) engine;
            for (int n : new int[]{N_SMALL, N_LARGE}) {
                try {
                    long start = System.nanoTime();
                    CompiledScript compiled = compilable.compile(sormurasClassScript(n));
                    long compileNs = System.nanoTime() - start;
                    bench("sormuras", "class", n, compileNs, rounds(n),
                        () -> evalNumber(compiled));
                } catch (Throwable e) {
                    error("sormuras", "class", n, e);
                }
            }
        } catch (Throwable e) {
            error("sormuras", "class", N_SMALL, e);
        }
        System.out.println("RESULT|sormuras|function|10|0|0|0|UNSUPPORTED: method body only");
    }

    private static void runJShell() {
        ScriptEngine engine = findEngine("jshell", "jshell");
        if (engine == null) {
            System.out.println("RESULT|jshell|class|10|0|0|0|UNSUPPORTED: engine not found");
            return;
        }
        if (!(engine instanceof Compilable compilable)) {
            System.out.println("RESULT|jshell|class|10|0|0|0|UNSUPPORTED: not Compilable");
            return;
        }
        for (int n : new int[]{N_SMALL, N_LARGE}) {
            try {
                long start = System.nanoTime();
                CompiledScript compiled = compilable.compile(jshellClassScript(n));
                long compileNs = System.nanoTime() - start;
                bench("jshell", "class", n, compileNs, jshellRounds(n),
                    () -> evalNumber(compiled));
            } catch (Throwable e) {
                error("jshell", "class", n, e);
            }
        }
        for (int n : new int[]{N_SMALL, N_LARGE}) {
            try {
                String script = "int fibonacci(int n) { if (n <= 1) return n; return fibonacci(n - 1) + fibonacci(n - 2); }%nfibonacci(%d)".formatted(n);
                long start = System.nanoTime();
                CompiledScript compiled = compilable.compile(script);
                long compileNs = System.nanoTime() - start;
                bench("jshell", "function", n, compileNs, jshellRounds(n),
                    () -> evalNumber(compiled));
            } catch (Throwable e) {
                error("jshell", "function", n, e);
            }
        }
    }

    private static void runSpel() {
        try {
            SpelExpressionParser parser = new SpelExpressionParser();
            long start = System.nanoTime();
            Expression expression = parser.parseExpression(
                "#SLOTAFLOW == 1 && #TEMP > #LIMIT");
            long compileNs = System.nanoTime() - start;

            SimpleEvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding()
                .build();
            context.setVariable("SLOTAFLOW", 1);
            context.setVariable("TEMP", 130);
            context.setVariable("LIMIT", 120);

            int rounds = ROUNDS_SMALL;
            bench("spel", "expression", 0, compileNs, rounds,
                () -> Boolean.TRUE.equals(expression.getValue(context, Boolean.class)) ? 1 : 0);
        } catch (Throwable e) {
            error("spel", "expression", 0, e);
        }
        System.out.println("RESULT|spel|class|10|0|0|0|UNSUPPORTED: expression language only");
        System.out.println("RESULT|spel|function|10|0|0|0|UNSUPPORTED: expression language only");
    }

    private static void bench(String engine, String form, int n, long compileNs, int rounds,
        IntSupplier body) {
        try {
            int expected = n <= 0 ? 1 : fib(n);
            int actual = body.getAsInt();
            if (n > 0 && actual != expected) {
                System.out.printf(Locale.ROOT, "RESULT|%s|%s|%d|%.3f|0|%d|WRONG_RESULT:%d%n",
                    engine, form, n, compileNs / 1_000_000.0, rounds, actual);
                return;
            }
            int warmup = Math.max(rounds / 5, 20);
            for (int i = 0; i < warmup; i++) {
                body.getAsInt();
            }
            long start = System.nanoTime();
            for (int i = 0; i < rounds; i++) {
                body.getAsInt();
            }
            long elapsed = System.nanoTime() - start;
            System.out.printf(Locale.ROOT,
                "RESULT|%s|%s|%d|%.3f|%.3f|%d|OK%n",
                engine, form, n, compileNs / 1_000_000.0,
                elapsed / 1_000.0 / rounds, rounds);
        } catch (Throwable e) {
            error(engine, form, n, e);
        }
    }

    private static void error(String engine, String form, int n, Throwable e) {
        String message = e.getClass().getSimpleName() + ": " + e.getMessage();
        message = message.replace('\n', ' ').replace('|', '/');
        if (message.length() > 300) {
            message = message.substring(0, 300);
        }
        System.out.printf(Locale.ROOT, "RESULT|%s|%s|%d|0|0|0|ERROR:%s%n",
            engine, form, n, message);
    }

    private static int invoke(Method method, Object instance, int n) {
        try {
            return (Integer) method.invoke(instance, n);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static int evalNumber(ScriptEngine engine, String script) {
        try {
            return number(engine.eval(script));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static int evalNumber(CompiledScript compiled) {
        try {
            return number(compiled.eval());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static int number(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException("not a number: " + value);
    }

    private static int fib(int n) {
        return n <= 1 ? n : fib(n - 1) + fib(n - 2);
    }

    private static int rounds(int n) {
        return n == N_SMALL ? ROUNDS_SMALL : ROUNDS_LARGE;
    }

    /**
     * JShell 的 JSR-223 eval 每次都会重放整个片段，单次约 1 秒，单独降低轮数。
     *
     * <p>The JShell JSR-223 eval replays the whole snippet on every call (about one second per
     * call on the benchmark host), so it uses a reduced round count.</p>
     *
     * @param n 参数 / Parameter
     * @return 轮数 / Rounds
     */
    private static int jshellRounds(int n) {
        return n == N_SMALL ? 30 : 3;
    }

    private static int envInt(String name, int defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    private static ScriptEngine findEngine(String name, String classHint) {
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName(name);
        if (engine != null && matches(engine, classHint)) {
            return engine;
        }
        for (ScriptEngineFactory factory : manager.getEngineFactories()) {
            ScriptEngine candidate = factory.getScriptEngine();
            if (matches(candidate, classHint)) {
                return candidate;
            }
        }
        return engine;
    }

    private static boolean matches(ScriptEngine engine, String classHint) {
        return classHint == null
            || engine.getClass().getName().toLowerCase(Locale.ROOT).contains(classHint);
    }

    private static String javaClassSource() {
        return """
            public class Fibonacci {
                public int execute(int n) {
                    if (n <= 1) {
                        return n;
                    }
                    return execute(n - 1) + execute(n - 2);
                }
            }
            """;
    }

    private static String javaClassSourceNoArg(int n) {
        return """
            public class Fibonacci {
                public int execute() {
                    return fib(%d);
                }
                private int fib(int n) {
                    if (n <= 1) {
                        return n;
                    }
                    return fib(n - 1) + fib(n - 2);
                }
            }
            """.formatted(n);
    }

    private static String liquorClassScript(int n) {
        return """
            class Fibonacci {
                int execute(int n) {
                    if (n <= 1) {
                        return n;
                    }
                    return execute(n - 1) + execute(n - 2);
                }
            }
            new Fibonacci().execute(%d)
            """.formatted(n);
    }

    private static String sormurasClassScript(int n) {
        return "class Fibonacci { int execute(int n) { if (n <= 1) return n; return execute(n - 1) + execute(n - 2); } } return new Fibonacci().execute("
            + n + ");";
    }

    private static String jshellClassScript(int n) {
        return """
            class Fibonacci {
                int execute(int n) {
                    if (n <= 1) {
                        return n;
                    }
                    return execute(n - 1) + execute(n - 2);
                }
            }
            new Fibonacci().execute(%d)
            """.formatted(n);
    }
}