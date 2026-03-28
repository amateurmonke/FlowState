package com.flowstate.factory;

import com.flowstate.model.NodeType;
import com.flowstate.node.INode;

import java.util.Map;

// Factory Pattern: encapsulates node creation logic
public interface NodeFactory {
    INode createNode(String id, NodeType type, Map<String, Object> config);
}
