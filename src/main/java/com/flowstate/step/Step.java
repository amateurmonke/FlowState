package com.flowstate.step;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;

import java.util.Map;

/**
 * Strategy interface (Behavioral — Strategy Pattern).
 *
 * Each implementation encapsulates an ETL action (read_csv, filter, aggregate, etc.).
 * The execution engine selects the right strategy at runtime via the StepFactory.
 *
 * GRASP Polymorphism: behaviour varies by implementation, not by conditionals.
 */
public interface Step {
    StepResult execute(WorkflowContext context, Map<String, Object> config);
}
