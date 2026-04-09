package com.flowstate.execution;

import com.flowstate.model.StepResult;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable result of a workflow execution (Creational — Builder Pattern).
 *
 * Built incrementally by the ExecutionEngine as each step completes.
 */
public class ExecutionResult {

    private final String workflowId;
    private final boolean success;
    private final Map<String, StepResult> stepResults;

    private ExecutionResult(String workflowId, boolean success, Map<String, StepResult> stepResults) {
        this.workflowId = workflowId;
        this.success = success;
        this.stepResults = stepResults;
    }

    public String getWorkflowId()              { return workflowId; }
    public boolean isSuccess()                  { return success; }
    public Map<String, StepResult> getStepResults() { return stepResults; }

    public static Builder builder(String workflowId) {
        return new Builder(workflowId);
    }

    public static final class Builder {
        private final String workflowId;
        private final Map<String, StepResult> results = new LinkedHashMap<>();

        private Builder(String workflowId) { this.workflowId = workflowId; }

        public Builder addStepResult(String name, StepResult result) {
            results.put(name, result);
            return this;
        }

        public ExecutionResult build() {
            boolean ok = results.values().stream().allMatch(StepResult::success);
            return new ExecutionResult(workflowId, ok, Collections.unmodifiableMap(new LinkedHashMap<>(results)));
        }
    }
}
