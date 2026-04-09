package com.flowstate.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowstate.execution.ExecutionEngine;
import com.flowstate.execution.ExecutionResult;
import com.flowstate.model.StepDefinition;
import com.flowstate.model.StepResult;
import com.flowstate.model.Workflow;
import com.flowstate.repository.WorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Business logic for workflow CRUD and execution.
 *
 * GRASP Controller: coordinates between the web layer and domain objects.
 */
@Service
@Transactional
public class WorkflowService {

    private final WorkflowRepository repository;
    private final ExecutionEngine engine;
    private final ObjectMapper objectMapper;

    public WorkflowService(WorkflowRepository repository, ExecutionEngine engine, ObjectMapper objectMapper) {
        this.repository = repository;
        this.engine = engine;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<Workflow> findAll() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Workflow findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + id));
    }

    public Workflow save(Workflow workflow) { return repository.save(workflow); }

    public void delete(String id) { repository.deleteById(id); }

    /**
     * Parses the workflow JSON definition and executes the DAG pipeline.
     */
    @SuppressWarnings("unchecked")
    public ExecutionResult execute(String workflowId) {
        Workflow workflow = findById(workflowId);
        try {
            Map<String, Object> def = objectMapper.readValue(workflow.getDefinition(), Map.class);
            Map<String, Object> input = (Map<String, Object>) def.getOrDefault("input", Map.of());
            List<StepDefinition> steps = objectMapper.convertValue(
                    def.get("steps"), new TypeReference<List<StepDefinition>>() {});
            return engine.execute(workflowId, input, steps);
        } catch (Exception e) {
            return ExecutionResult.builder(workflowId)
                    .addStepResult("parse", new StepResult(false, "Invalid workflow JSON: " + e.getMessage()))
                    .build();
        }
    }
}
