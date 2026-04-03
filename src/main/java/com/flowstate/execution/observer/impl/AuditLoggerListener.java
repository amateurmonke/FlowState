package com.flowstate.execution.observer.impl;

import com.flowstate.execution.observer.ExecutionListener;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AuditLoggerListener implements ExecutionListener {
    
    private static final Logger auditLog = LoggerFactory.getLogger("WorkflowAudit");

    @Override
    public void onWorkflowStarted(String workflowId) {
        auditLog.info("[AUDIT] Workflow [{}] STARTED", workflowId);
    }

    @Override
    public void onNodeExecuted(String workflowId, INode node, NodeResult result) {
        String status = result.isSuccess() ? "SUCCESS" : "FAILED";
        auditLog.info("[AUDIT] Workflow [{}] | Node [{}] ({}) executed. Status: {} | Message: {}", 
                workflowId, node.getId(), node.getType(), status, result.getMessage());
    }

    @Override
    public void onWorkflowCompleted(String workflowId, boolean success) {
        String status = success ? "COMPLETED" : "TERMINATED WITH ERRORS";
        auditLog.info("[AUDIT] Workflow [{}] {}", workflowId, status);
    }
}
