package com.flowstate.node;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;

public interface INode {
    NodeResult execute(WorkflowContext context);
    String getId();
    NodeType getType();
}
