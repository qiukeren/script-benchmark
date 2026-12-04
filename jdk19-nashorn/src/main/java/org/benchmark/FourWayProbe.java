package org.benchmark;

import com.googlecode.aviator.AviatorEvaluator;
import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import com.ql.util.express.InstructionSet;
import org.mvel2.MVEL;
import org.springframework.expression.AccessException;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.IndexAccessor;
import org.springframework.expression.TypedValue;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 四选一探针：SpEL / Aviator / QLExpress / MVEL 统一用「VID 变量表」求值。
 *
 * <p>Four-way probe: SpEL, Aviator, QLExpress and MVEL all evaluate against the same VID map,
 * mirroring FDC alarm conditions.</p>
 *
 * <p>用法：{@code FOUR_ENGINE=spel|aviator|qlexpress|mvel} 只跑一个引擎；不设置则全部跑。</p>
 */
public final class FourWayProbe {

    private static final int WARMUP = 10_000;
    private static final int ITERATIONS = 100_000;
    private static final int ROUNDS = 5;
    private static final String[] WORKLOADS = {"arithmetic", "condition"};

    private static volatile long sink;

    private FourWayProbe() {
    }

    public static void main(String[] args) {
        String only = System.getenv().getOrDefault("FOUR_ENGINE", "").toLowerCase();
        Map<String, Adapter> adapters = new java.util.LinkedHashMap<>();
        adapters.put("spel", new SpelMapAdapter());
        adapters.put("aviator", new AviatorMapAdapter());
        adapters.put("qlexpress", new QlExpressMapAdapter());
        adapters.put("mvel", new MvelMapAdapter());

        System.out.printf("Four-way VID-map probe (%s)%n", System.getProperty("java.version"));
        for (Map.Entry<String, Adapter> entry : adapters.entrySet()) {
            if (!only.isEmpty() && !only.equals(entry.getKey())) {
                continue;
            }
            try {
                run(entry.getValue());
            } catch (Throwable t) {
                System.out.printf("SKIP %s -> %s: %s%n", entry.getKey(),
                    t.getClass().getSimpleName(), t.getMessage());
            }
        }
        System.out.println("sink=" + sink);
    }

    private static void run(Adapter adapter) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("a", 2.0);
        vars.put("b", 3.0);
        vars.put("prev", 4.0);
        vars.put("cur", 5.0);
        adapter.prepare(vars);

        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        for (int workload = 0; workload < WORKLOADS.length; workload++) {
            reset(vars);
            if (!(adapter.eval(workload) instanceof Boolean)) {
                throw new IllegalStateException(adapter.name() + " did not return Boolean");
            }

            for (int i = 0; i < WARMUP; i++) {
                mutate(vars, i);
                sink += Boolean.TRUE.equals(adapter.eval(workload)) ? 1 : 0;
            }

            double[] rounds = new double[ROUNDS];
            for (int round = 0; round < ROUNDS; round++) {
                long start = bean.getCurrentThreadCpuTime();
                int local = 0;
                for (int i = 0; i < ITERATIONS; i++) {
                    mutate(vars, i);
                    local += Boolean.TRUE.equals(adapter.eval(workload)) ? 1 : 0;
                }
                long elapsed = bean.getCurrentThreadCpuTime() - start;
                sink += local;
                rounds[round] = elapsed / 1_000.0 / ITERATIONS;
            }
            Arrays.sort(rounds);
            System.out.printf("RESULT|%s|%s|%.3f%n", adapter.name(),
                WORKLOADS[workload], rounds[ROUNDS / 2]);
        }
    }

    private static void reset(Map<String, Object> vars) {
        vars.put("a", 2.0);
        vars.put("b", 3.0);
        vars.put("prev", 4.0);
        vars.put("cur", 5.0);
    }

    private static void mutate(Map<String, Object> vars, int i) {
        vars.put("a", (double) ((i & 7) + 1));
        vars.put("b", (double) ((i & 3) + 2));
        vars.put("prev", (double) ((i & 3) + 3));
        vars.put("cur", (double) ((i & 3) + 4));
    }

    private interface Adapter {
        String name();

        void prepare(Map<String, Object> vars);

        Object eval(int workload);
    }

    // ---------------------------------------------------------------- SpEL

    private static final class SpelMapAdapter implements Adapter {
        private final SpelExpressionParser parser = new SpelExpressionParser();
        private Expression[] expressions;
        private SimpleEvaluationContext context;

        @Override
        public String name() {
            return "SpEL 6.2.6";
        }

        @Override
        public void prepare(Map<String, Object> vars) {
            context = SimpleEvaluationContext.forReadOnlyDataBinding()
                .withIndexAccessors(new MapIndexAccessor())
                .build();
            context.setVariable("vars", vars);
            expressions = new Expression[]{
                parser.parseExpression("#vars['a'] * (#vars['a'] + #vars['b']) + 3 > 10"),
                parser.parseExpression("#vars['prev'] != 5.0 and #vars['cur'] == 5.0"),
            };
        }

        @Override
        public Object eval(int workload) {
            return expressions[workload].getValue(context, Boolean.class);
        }
    }

    // ---------------------------------------------------------------- Aviator

    private static final class AviatorMapAdapter implements Adapter {
        private com.googlecode.aviator.Expression[] expressions;
        private Map<String, Object> environment;

        @Override
        public String name() {
            return "Aviator 5.4.3";
        }

        @Override
        public void prepare(Map<String, Object> vars) {
            expressions = new com.googlecode.aviator.Expression[]{
                AviatorEvaluator.compile("vars.a * (vars.a + vars.b) + 3 > 10", true),
                AviatorEvaluator.compile("vars.prev != 5.0 && vars.cur == 5.0", true),
            };
            environment = new HashMap<>();
            environment.put("vars", vars);
        }

        @Override
        public Object eval(int workload) {
            return expressions[workload].execute(environment);
        }
    }

    // ---------------------------------------------------------------- QLExpress

    private static final class QlExpressMapAdapter implements Adapter {
        private ExpressRunner runner;
        private InstructionSet[] expressions;
        private DefaultContext<String, Object> context;

        @Override
        public String name() {
            return "QLExpress 3.3.4";
        }

        @Override
        public void prepare(Map<String, Object> vars) {
            runner = new ExpressRunner();
            context = new DefaultContext<>();
            context.put("vars", vars);
            try {
                expressions = new InstructionSet[]{
                    runner.parseInstructionSet(
                        "vars.a * (vars.a + vars.b) + 3 > 10"),
                    runner.parseInstructionSet(
                        "vars.prev != 5.0 && vars.cur == 5.0"),
                };
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public Object eval(int workload) {
            try {
                return runner.execute(expressions[workload], context, null, true, false);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    // ---------------------------------------------------------------- MVEL

    private static final class MvelMapAdapter implements Adapter {
        private java.io.Serializable[] expressions;
        private Map<String, Object> vars;

        @Override
        public String name() {
            return "MVEL 2.5.2";
        }

        @Override
        public void prepare(Map<String, Object> vars) {
            this.vars = vars;
            expressions = new java.io.Serializable[]{
                MVEL.compileExpression("a * (a + b) + 3 > 10"),
                MVEL.compileExpression("prev != 5.0 && cur == 5.0"),
            };
        }

        @Override
        public Object eval(int workload) {
            return MVEL.executeExpression(expressions[workload], vars);
        }
    }

    /**
     * Map 索引访问器，与生产 {@code SpelAlarmExpressionEvaluator} 一致。
     *
     * <p>Map index accessor matching the production evaluator.</p>
     */
    private static final class MapIndexAccessor implements IndexAccessor {
        @Override
        public Class<?>[] getSpecificTargetClasses() {
            return new Class<?>[]{Map.class};
        }

        @Override
        public boolean canRead(EvaluationContext context, Object target, Object name) {
            return target instanceof Map;
        }

        @Override
        public TypedValue read(EvaluationContext context, Object target, Object name)
            throws AccessException {
            if (!(target instanceof Map<?, ?> map)) {
                throw new AccessException("target is not a Map");
            }
            return new TypedValue(map.get(name));
        }

        @Override
        public boolean canWrite(EvaluationContext context, Object target, Object name) {
            return false;
        }

        @Override
        public void write(EvaluationContext context, Object target, Object name, Object newValue)
            throws AccessException {
            throw new AccessException("read-only index access");
        }
    }
}
