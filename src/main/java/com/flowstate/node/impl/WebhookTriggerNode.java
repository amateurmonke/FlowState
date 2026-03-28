package com.flowstate.node.impl;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;

import java.util.Map;

public class WebhookTriggerNode implements INode {
    private final String id;
    private final Map<String, Object> config;

    public WebhookTriggerNode(String id, Map<String, Object> config) {
        this.id = id;
        this.config = config;
    }

    @Override
    public NodeResult execute(WorkflowContext context) {
        // Execution logic handled by another team member
        return new NodeResult(true, "WebhookTriggerNode executed");
    }

    @Override
    public String getId() { return id; }

    @Override
    public NodeType getType() { return NodeType.TRIGGER; }

    public Map<String, Object> getConfig() { return config; }
}
