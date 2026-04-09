package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.util.List;
import java.util.Map;

/**
 * Transform step — removes rows that contain null or blank values in any column.
 */
public class RemoveNullsStep implements Step {

    @SuppressWarnings("unchecked")
    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object raw = context.get("dataset");
        if (!(raw instanceof List)) {
            return new StepResult(false, "No dataset in context");
        }

        List<Map<String, String>> data = (List<Map<String, String>>) raw;
        int before = data.size();

        List<Map<String, String>> cleaned = data.stream()
                .filter(row -> row.values().stream().noneMatch(v -> v == null || v.isBlank()))
                .toList();

        context.set("dataset", cleaned);
        return new StepResult(true,
                "Removed " + (before - cleaned.size()) + " rows with nulls, " + cleaned.size() + " remaining");
    }
}
