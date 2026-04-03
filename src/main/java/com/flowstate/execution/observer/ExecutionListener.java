package com.flowstate.execution.observer;

import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;

public interface ExecutionListener {
    void onWorkflowStarted(String workflowId);
    void onNodeExecuted(String workflowId, INode node, NodeResult result);
    void onWorkflowCompleted(String workflowId, boolean success);
}
