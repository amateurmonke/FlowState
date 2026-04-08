package com.flowstate.node.impl;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;

import java.util.Map;

/**
 * Action node that transforms a value already stored in the WorkflowContext.
 *
 * Config keys:
 *   - variable   : key of the context value to transform (required)
 *   - operation  : UPPERCASE | LOWERCASE | TRIM | TO_INT | TO_STRING (default UPPERCASE)
 *   - outputKey  : where to store the result (defaults to variable, i.e. in-place)
 */
public class TransformActionNode implements INode {

    private final String id;
    private final Map<String, Object> config;

    public TransformActionNode(String id, Map<String, Object> config) {
        this.id = id;
        this.config = config;
    }

    @Override
    public NodeResult execute(WorkflowContext context) {
        String variable  = (String) config.get("variable");
        String operation = ((String) config.getOrDefault("operation", "UPPERCASE")).toUpperCase();
        String outputKey = (String) config.getOrDefault("outputKey", variable);

        if (variable == null || variable.isBlank()) {
            return new NodeResult(false, "Transform failed: 'variable' config key is required");
        }

        Object value = context.get(variable);
        if (value == null) {
            return new NodeResult(false, "Transform failed: context has no value for key '" + variable + "'");
        }

        try {
            Object transformed = applyOperation(operation, value);
            context.set(outputKey, transformed);
            return new NodeResult(true,
                    "Transformed '" + variable + "' via " + operation + " -> " + transformed);
        } catch (Exception e) {
            return new NodeResult(false, "Transform error: " + e.getMessage());
        }
    }

    private Object applyOperation(String operation, Object value) {
        return switch (operation) {
            case "UPPERCASE"  -> value.toString().toUpperCase();
            case "LOWERCASE"  -> value.toString().toLowerCase();
            case "TRIM"       -> value.toString().trim();
            case "TO_INT"     -> Integer.parseInt(value.toString().trim());
            case "TO_STRING"  -> value.toString();
            default -> throw new IllegalArgumentException("Unknown operation: " + operation);
        };
    }

    @Override
    public String getId()       { return id; }

    @Override
    public NodeType getType()   { return NodeType.ACTION; }
}
