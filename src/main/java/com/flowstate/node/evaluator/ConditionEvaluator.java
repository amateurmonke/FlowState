package com.flowstate.node.evaluator;

public interface ConditionEvaluator {
    boolean evaluate(Object actual, Object expected);
}
