package com.flowstate.node.evaluator;

import com.flowstate.node.evaluator.impl.ContainsEvaluator;
import com.flowstate.node.evaluator.impl.EqualsEvaluator;
import com.flowstate.node.evaluator.impl.GreaterThanEvaluator;
import com.flowstate.node.evaluator.impl.LessThanEvaluator;

import java.util.HashMap;
import java.util.Map;

public class EvaluatorStrategyRegistry {
    private static final Map<String, ConditionEvaluator> strategies = new HashMap<>();

    static {
        strategies.put("EQUALS",       new EqualsEvaluator());
        strategies.put("GREATER_THAN", new GreaterThanEvaluator());
        strategies.put("LESS_THAN",    new LessThanEvaluator());
        strategies.put("CONTAINS",     new ContainsEvaluator());
    }

    public static ConditionEvaluator getStrategy(String operator) {
        return strategies.getOrDefault(
                operator != null ? operator.toUpperCase() : "EQUALS",
                new EqualsEvaluator());
    }
}
