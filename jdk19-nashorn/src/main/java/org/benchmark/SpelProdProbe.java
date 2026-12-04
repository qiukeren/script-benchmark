package org.benchmark;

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
 * SpEL 生产形态探针：对比「上下文复用」与「每次新建上下文并绑定变量」。
 *
 * <p>SpEL production-shape probe: compares a reused evaluation context with creating and binding
 * a fresh {@link SimpleEvaluationContext} on every call, mirroring
 * {@code SpelAlarmExpressionEvaluator}.</p>
 */
public final class SpelProdProbe {

    private static final int WARMUP = 10_000;
    private static final int ITERATIONS = 100_000;
    private static final int ROUNDS = 5;

    private SpelProdProbe() {
    }

    public static void main(String[] args) {
        SpelExpressionParser parser = new SpelExpressionParser();
        Expression arithmetic =
            parser.parseExpression("#vars['a'] * (#vars['a'] + #vars['b']) + 3 > 10");
        Expression condition =
            parser.parseExpression("#vars['prev'] != 5.0 and #vars['cur'] == 5.0");

        Map<String, Double> values = new HashMap<>();
        values.put("a", 1.0);
        values.put("b", 2.0);
        values.put("prev", 3.0);
        values.put("cur", 4.0);

        System.out.printf("SpEL production probe (%s)%n", System.getProperty("java.version"));
        measure("arithmetic / reuse ctx + rebind", arithmetic, values, false);
        measure("arithmetic / fresh ctx + rebind", arithmetic, values, true);
        measure("condition / reuse ctx + rebind", condition, values, false);
        measure("condition / fresh ctx + rebind", condition, values, true);
    }

    private static void measure(String label, Expression expression, Map<String, Double> values,
                                boolean freshContext) {
        for (int i = 0; i < WARMUP; i++) {
            mutate(values, i);
            eval(expression, values, freshContext);
        }
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        double[] rounds = new double[ROUNDS];
        for (int round = 0; round < ROUNDS; round++) {
            long start = bean.getCurrentThreadCpuTime();
            for (int i = 0; i < ITERATIONS; i++) {
                mutate(values, i);
                eval(expression, values, freshContext);
            }
            rounds[round] = (bean.getCurrentThreadCpuTime() - start) / 1_000.0 / ITERATIONS;
        }
        Arrays.sort(rounds);
        System.out.printf("%-32s %8.3f us/op%n", label, rounds[ROUNDS / 2]);
    }

    private static void mutate(Map<String, Double> values, int i) {
        values.put("a", (double) ((i & 7) + 1));
        values.put("b", (double) ((i & 3) + 2));
        values.put("prev", (double) ((i & 3) + 3));
        values.put("cur", (double) ((i & 3) + 4));
    }

    private static boolean eval(Expression expression, Map<String, Double> values,
                                boolean freshContext) {
        SimpleEvaluationContext context;
        if (freshContext) {
            context = SimpleEvaluationContext.forReadOnlyDataBinding()
                .withIndexAccessors(new MapIndexAccessor())
                .build();
        } else {
            context = REUSED.get();
            if (context == null) {
                context = SimpleEvaluationContext.forReadOnlyDataBinding()
                    .withIndexAccessors(new MapIndexAccessor())
                    .build();
                REUSED.set(context);
            }
        }
        context.setVariable("vars", values);
        // 生产实现同时把每个 VID 绑定成独立变量 / production also binds each VID separately
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        return Boolean.TRUE.equals(expression.getValue(context, Boolean.class));
    }

    private static final ThreadLocal<SimpleEvaluationContext> REUSED = new ThreadLocal<>();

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
