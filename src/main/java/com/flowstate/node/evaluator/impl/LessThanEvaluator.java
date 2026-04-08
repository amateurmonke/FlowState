package com.flowstate.node.evaluator.impl;

import com.flowstate.node.evaluator.ConditionEvaluator;

/**
 * Strategy: evaluates actual < expected (numeric comparison).
 * Returns false when either value is null or non-numeric.
 */
public class LessThanEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object actual, Object expected) {
        if (actual == null || expected == null) return false;
        try {
            double a = Double.parseDouble(actual.toString());
            double e = Double.parseDouble(expected.toString());
            return a < e;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
