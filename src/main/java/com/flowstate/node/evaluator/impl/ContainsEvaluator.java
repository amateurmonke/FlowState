package com.flowstate.node.evaluator.impl;

import com.flowstate.node.evaluator.ConditionEvaluator;

/**
 * Strategy: evaluates whether the string representation of actual
 * contains the string representation of expected (case-insensitive).
 * Returns false when either value is null.
 */
public class ContainsEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object actual, Object expected) {
        if (actual == null || expected == null) return false;
        return actual.toString().toLowerCase().contains(expected.toString().toLowerCase());
    }
}
