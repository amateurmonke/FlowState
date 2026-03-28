package com.flowstate.model;

public class Connection {
    private String sourceNodeId;
    private String targetNodeId;
    private String conditionLabel;

    public Connection(String sourceNodeId, String targetNodeId, String conditionLabel) {
        this.sourceNodeId = sourceNodeId;
        this.targetNodeId = targetNodeId;
        this.conditionLabel = conditionLabel;
    }

    public String getSourceNodeId() { return sourceNodeId; }
    public String getTargetNodeId() { return targetNodeId; }
    public String getConditionLabel() { return conditionLabel; }
}
