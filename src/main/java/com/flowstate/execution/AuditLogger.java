package com.flowstate.execution;

import com.flowstate.model.StepResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Concrete observer (Behavioral — Observer Pattern).
 *
 * Logs workflow lifecycle events to SLF4J for audit and demo visibility.
 */
@Component
public class AuditLogger implements ExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(AuditLogger.class);

    @Override
    public void onWorkflowStarted(String workflowId) {
        log.info("▶ Workflow '{}' started", workflowId);
    }

    @Override
    public void onStepExecuted(String workflowId, String stepName, StepResult result) {
        log.info("  {} [{}] — {}", result.success() ? "✓" : "✗", stepName, result.message());
    }

    @Override
    public void onWorkflowCompleted(String workflowId, boolean success) {
        log.info("■ Workflow '{}' completed: {}", workflowId, success ? "SUCCESS" : "FAILED");
    }
}
