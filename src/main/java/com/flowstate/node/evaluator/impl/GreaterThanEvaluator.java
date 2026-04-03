package com.flowstate.node.evaluator.impl;

import com.flowstate.node.evaluator.ConditionEvaluator;

public class GreaterThanEvaluator implements ConditionEvaluator {
    @Override
    public boolean evaluate(Object actual, Object expected) {
        if (actual == null || expected == null)
            return false;
        try {
            double actualNum = Double.parseDouble(actual.toString());
            double expectedNum = Double.parseDouble(expected.toString());

            return actualNum > expectedNum;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
