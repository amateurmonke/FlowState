package com.flowstate.execution;

import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;

public class NodeCommandImpl implements NodeCommand {

    private final INode node;
    private final WorkflowContext context;

    public NodeCommandImpl(INode node, WorkflowContext context) {
        this.node = node;
        this.context = context;
    }

    @Override
    public NodeResult execute() {
        return node.execute(context);
    }

    @Override
    public String getNodeId() {
        return node.getId();
    }
}
