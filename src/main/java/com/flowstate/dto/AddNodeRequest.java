package com.flowstate.dto;

import com.flowstate.model.NodeType;

import java.util.Map;

public class AddNodeRequest {
    private String nodeId;
    private NodeType type;
    private Map<String, Object> config;

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }

    public NodeType getType() { return type; }
    public void setType(NodeType type) { this.type = type; }

    public Map<String, Object> getConfig() { return config; }
    public void setConfig(Map<String, Object> config) { this.config = config; }
}
