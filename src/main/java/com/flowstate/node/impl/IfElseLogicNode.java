package com.flowstate.node.impl;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;
import com.flowstate.node.evaluator.ConditionEvaluator;
import com.flowstate.node.evaluator.EvaluatorStrategyRegistry;

import java.util.Map;

public class IfElseLogicNode implements INode {
    private final String id;
    private final Map<String, Object> config;

    public IfElseLogicNode(String id, Map<String, Object> config) {
        this.id = id;
        this.config = config;
    }

    // GRASP Information Expert: Node knows its config and uses it to decide the
    // outcome.
    @Override
    public NodeResult execute(WorkflowContext context) {
        // Accept either "field" or "variable" as the context key name
        String variable = config.containsKey("field")
                ? (String) config.get("field")
                : (String) config.get("variable");
        String operator = (String) config.get("operator");
        Object targetValue = config.get("value");

        String trueLabel = (String) config.getOrDefault("trueLabel", "True");
        String falseLabel = (String) config.getOrDefault("falseLabel", "False");

        Object actualValue = context.get(variable);

        ConditionEvaluator evaluator = EvaluatorStrategyRegistry.getStrategy(operator);
        boolean conditionMet = evaluator.evaluate(actualValue, targetValue);

        String chosenPathLabel = conditionMet ? trueLabel : falseLabel;

        return new NodeResult(true, chosenPathLabel);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public NodeType getType() {
        return NodeType.LOGIC;
    }

    public Map<String, Object> getConfig() {
        return config;
    }
}
