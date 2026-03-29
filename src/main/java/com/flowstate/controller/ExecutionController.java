package com.flowstate.controller;

import com.flowstate.execution.ExecutionResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.service.ExecutionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/executions")
public class ExecutionController {

    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping("/{workflowId}")
    public ResponseEntity<ExecutionResult> triggerWithContext(
            @PathVariable String workflowId,
            @RequestBody(required = false) Map<String, Object> contextData) {

        WorkflowContext context = new WorkflowContext();
        if (contextData != null) {
            contextData.forEach(context::set);
        }
        ExecutionResult result = executionService.executeWorkflow(workflowId, context);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{workflowId}/run")
    public ResponseEntity<ExecutionResult> triggerNoContext(@PathVariable String workflowId) {
        ExecutionResult result = executionService.executeWorkflow(workflowId);
        return ResponseEntity.ok(result);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
