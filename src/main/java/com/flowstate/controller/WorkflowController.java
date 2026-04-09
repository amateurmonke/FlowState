package com.flowstate.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowstate.execution.ExecutionResult;
import com.flowstate.model.Workflow;
import com.flowstate.service.WorkflowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API controller for workflow CRUD and execution.
 */
@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService service;
    private final ObjectMapper objectMapper;

    public WorkflowController(WorkflowService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public List<Workflow> list() { return service.findAll(); }

    @GetMapping("/{id}")
    public Workflow get(@PathVariable String id) { return service.findById(id); }

    @PostMapping
    public Workflow create(@RequestBody Map<String, Object> body) throws Exception {
        String id = (String) body.get("id");
        String name = (String) body.get("name");
        String definition = objectMapper.writeValueAsString(body.get("definition"));
        return service.save(new Workflow(id, name, definition));
    }

    @PostMapping("/{id}/run")
    public ExecutionResult run(@PathVariable String id) { return service.execute(id); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) { service.delete(id); }
}
