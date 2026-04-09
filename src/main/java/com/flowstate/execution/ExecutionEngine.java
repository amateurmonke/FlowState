package com.flowstate.execution;

import com.flowstate.factory.StepFactory;
import com.flowstate.model.StepDefinition;
import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * DAG-based execution engine.
 *
 * Parses step definitions into a Directed Acyclic Graph, performs a
 * topological sort (Kahn's algorithm), and executes steps in dependency order.
 * Each step shares a {@link WorkflowContext} for data passing.
 *
 * GRASP Controller: acts as the coordinator for the entire execution flow.
 * GRASP High Cohesion: only orchestrates — delegates actual work to Steps.
 */
@Component
public class ExecutionEngine {

    private final StepFactory factory;
    private final List<ExecutionListener> listeners;

    public ExecutionEngine(StepFactory factory, List<ExecutionListener> listeners) {
        this.factory = factory;
        this.listeners = listeners != null ? listeners : List.of();
    }

    public ExecutionResult execute(String workflowId, Map<String, Object> input, List<StepDefinition> steps) {
        // Seed shared context with input values
        WorkflowContext context = new WorkflowContext();
        input.forEach(context::set);

        List<StepDefinition> sorted = topologicalSort(steps);
        ExecutionResult.Builder result = ExecutionResult.builder(workflowId);

        listeners.forEach(l -> l.onWorkflowStarted(workflowId));

        for (StepDefinition def : sorted) {
            Step step = factory.create(def.getAction());
            StepResult sr = step.execute(context, def.getConfig());
            result.addStepResult(def.getName(), sr);
            listeners.forEach(l -> l.onStepExecuted(workflowId, def.getName(), sr));

            if (!sr.success()) break; // stop pipeline on failure
        }

        ExecutionResult er = result.build();
        listeners.forEach(l -> l.onWorkflowCompleted(workflowId, er.isSuccess()));
        return er;
    }

    /**
     * Kahn's algorithm — BFS topological sort respecting depends_on edges.
     */
    private List<StepDefinition> topologicalSort(List<StepDefinition> steps) {
        Map<String, StepDefinition> byName = new LinkedHashMap<>();
        Map<String, Integer> inDegree = new LinkedHashMap<>();
        Map<String, List<String>> dependents = new HashMap<>();

        for (StepDefinition s : steps) {
            byName.put(s.getName(), s);
            inDegree.put(s.getName(), s.getDependsOn().size());
            for (String dep : s.getDependsOn()) {
                dependents.computeIfAbsent(dep, k -> new ArrayList<>()).add(s.getName());
            }
        }

        Queue<String> queue = new ArrayDeque<>();
        for (var entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) queue.add(entry.getKey());
        }

        List<StepDefinition> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            String name = queue.poll();
            sorted.add(byName.get(name));
            for (String dep : dependents.getOrDefault(name, List.of())) {
                inDegree.merge(dep, -1, Integer::sum);
                if (inDegree.get(dep) == 0) queue.add(dep);
            }
        }

        if (sorted.size() != steps.size()) {
            throw new IllegalArgumentException("Cycle detected in workflow DAG");
        }
        return sorted;
    }
}
