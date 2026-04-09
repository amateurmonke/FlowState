package com.flowstate.execution;

import com.flowstate.model.StepResult;

/**
 * Observer interface (Behavioral — Observer Pattern).
 *
 * Implementations are notified of workflow lifecycle events without
 * coupling the execution engine to logging, auditing, or monitoring.
 *
 * GRASP Low Coupling: the engine fires events; listeners react independently.
 */
public interface ExecutionListener {
    void onWorkflowStarted(String workflowId);
    void onStepExecuted(String workflowId, String stepName, StepResult result);
    void onWorkflowCompleted(String workflowId, boolean success);
}
