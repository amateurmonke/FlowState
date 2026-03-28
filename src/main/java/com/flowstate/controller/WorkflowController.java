package com.flowstate.controller;

import com.flowstate.dto.AddConnectionRequest;
import com.flowstate.dto.AddNodeRequest;
import com.flowstate.dto.CreateWorkflowRequest;
import com.flowstate.model.Workflow;
import com.flowstate.service.WorkflowService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<Workflow> createWorkflow(@RequestBody CreateWorkflowRequest request) {
        Workflow workflow = workflowService.createWorkflow(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(workflow);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workflow> getWorkflow(@PathVariable String id) {
        Workflow workflow = workflowService.getWorkflow(id);
        return ResponseEntity.ok(workflow);
    }

    @PostMapping("/{id}/nodes")
    public ResponseEntity<Workflow> addNode(@PathVariable String id, @RequestBody AddNodeRequest request) {
        Workflow workflow = workflowService.addNode(id, request);
        return ResponseEntity.ok(workflow);
    }

    @PostMapping("/{id}/connections")
    public ResponseEntity<Workflow> addConnection(@PathVariable String id, @RequestBody AddConnectionRequest request) {
        Workflow workflow = workflowService.addConnection(id, request);
        return ResponseEntity.ok(workflow);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
