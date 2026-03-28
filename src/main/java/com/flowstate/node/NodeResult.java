package com.flowstate.node;

// Placeholder result returned when a node executes (used by execution team member)
public class NodeResult {
    private boolean success;
    private String message;

    public NodeResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
