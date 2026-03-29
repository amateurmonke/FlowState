package com.flowstate.service;

import com.flowstate.execution.ExecutionEngine;
import com.flowstate.execution.ExecutionResult;
import com.flowstate.model.Workflow;
import com.flowstate.model.WorkflowContext;
import org.springframework.stereotype.Service;

@Service
public class ExecutionService {

    private final WorkflowService workflowService;
    private final ExecutionEngine executionEngine;

    public ExecutionService(WorkflowService workflowService, ExecutionEngine executionEngine) {
        this.workflowService = workflowService;
        this.executionEngine = executionEngine;
    }

    public ExecutionResult executeWorkflow(String workflowId) {
        Workflow workflow = workflowService.getWorkflow(workflowId);
        WorkflowContext context = new WorkflowContext();
        return executionEngine.execute(workflow, context);
    }

    public ExecutionResult executeWorkflow(String workflowId, WorkflowContext context) {
        Workflow workflow = workflowService.getWorkflow(workflowId);
        return executionEngine.execute(workflow, context);
    }
}
