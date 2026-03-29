package com.flowstate.execution;

import com.flowstate.node.NodeResult;

public interface NodeCommand {
    NodeResult execute();

    String getNodeId();
}
