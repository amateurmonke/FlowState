package com.flowstate.node.evaluator.impl;

import com.flowstate.node.evaluator.ConditionEvaluator;
import java.util.Objects;

public class EqualsEvaluator implements ConditionEvaluator {
    @Override
    public boolean evaluate(Object actual, Object expected) {
        if (actual == null || expected == null) {
            return Objects.equals(actual, expected);
        }

        return actual.toString().equals(expected.toString());
    }
}
