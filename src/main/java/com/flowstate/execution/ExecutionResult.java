package com.flowstate.execution;

import com.flowstate.node.NodeResult;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExecutionResult {

    private final String workflowId;
    private final boolean success;
    private final String errorMessage;
    private final Map<String, NodeResult> nodeResults;

    private ExecutionResult(Builder builder) {
        this.workflowId = builder.workflowId;
        this.success = builder.success;
        this.errorMessage = builder.errorMessage;
        this.nodeResults = Collections.unmodifiableMap(new LinkedHashMap<>(builder.nodeResults));
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Map<String, NodeResult> getNodeResults() {
        return nodeResults;
    }

    public static Builder builder(String workflowId) {
        return new Builder(workflowId);
    }

    public static final class Builder {
        private final String workflowId;
        private boolean success = true;
        private String errorMessage;
        private final Map<String, NodeResult> nodeResults = new LinkedHashMap<>();

        private Builder(String workflowId) {
            this.workflowId = workflowId;
        }

        public Builder addNodeResult(String nodeId, NodeResult result) {
            nodeResults.put(nodeId, result);
            return this;
        }

        public Builder failed(String errorMessage) {
            this.success = false;
            this.errorMessage = errorMessage;
            return this;
        }

        public ExecutionResult build() {
            return new ExecutionResult(this);
        }
    }
}
