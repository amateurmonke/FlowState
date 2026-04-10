package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Transform step — removes rows that contain null or blank values in any column.
 *
 * When the dataset is a Stream, chains a lazy filter without materializing rows.
 * When the dataset is a List (legacy), filters in-memory as before.
 */
public class RemoveNullsStep implements Step {

    @SuppressWarnings("unchecked")
    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object raw = context.get("dataset");

        if (raw instanceof Stream) {
            Stream<Map<String, String>> stream = (Stream<Map<String, String>>) raw;
            context.set("dataset",
                    stream.filter(row -> row.values().stream().noneMatch(v -> v == null || v.isBlank())));
            return new StepResult(true, "Null removal filter staged (streaming)");
        }

        if (raw instanceof List) {
            List<Map<String, String>> data = (List<Map<String, String>>) raw;
            int before = data.size();
            List<Map<String, String>> cleaned = data.stream()
                    .filter(row -> row.values().stream().noneMatch(v -> v == null || v.isBlank()))
                    .toList();
            context.set("dataset", cleaned);
            return new StepResult(true,
                    "Removed " + (before - cleaned.size()) + " rows with nulls, " + cleaned.size() + " remaining");
        }

        return new StepResult(false, "No dataset in context");
    }
}
