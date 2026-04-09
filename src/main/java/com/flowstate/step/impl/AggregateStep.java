package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transform step — groups rows by a column and computes an aggregate.
 *
 * Config keys:
 *   - groupBy   : column name to group by (required)
 *   - operation : COUNT | SUM | AVG (default COUNT)
 *   - field     : column to aggregate over (required for SUM/AVG)
 */
public class AggregateStep implements Step {

    @SuppressWarnings("unchecked")
    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object raw = context.get("dataset");
        if (!(raw instanceof List)) {
            return new StepResult(false, "No dataset in context");
        }

        List<Map<String, String>> data = (List<Map<String, String>>) raw;
        String groupBy = (String) config.get("groupBy");
        String op = ((String) config.getOrDefault("operation", "COUNT")).toUpperCase();
        String field = (String) config.get("field");

        if (groupBy == null) {
            return new StepResult(false, "Aggregate requires 'groupBy' in config");
        }
        if ((op.equals("SUM") || op.equals("AVG")) && field == null) {
            return new StepResult(false, "Aggregate " + op + " requires 'field' in config");
        }

        // Group rows
        Map<String, List<Map<String, String>>> groups = new LinkedHashMap<>();
        for (Map<String, String> row : data) {
            groups.computeIfAbsent(row.getOrDefault(groupBy, ""), k -> new ArrayList<>()).add(row);
        }

        // Compute aggregate per group
        List<Map<String, String>> result = new ArrayList<>();
        for (var entry : groups.entrySet()) {
            Map<String, String> outRow = new LinkedHashMap<>();
            outRow.put(groupBy, entry.getKey());
            outRow.put(op.toLowerCase(), switch (op) {
                case "SUM" -> formatNum(entry.getValue().stream()
                        .mapToDouble(r -> parseNum(r.get(field))).sum());
                case "AVG" -> formatNum(entry.getValue().stream()
                        .mapToDouble(r -> parseNum(r.get(field))).average().orElse(0));
                default    -> String.valueOf(entry.getValue().size()); // COUNT
            });
            result.add(outRow);
        }

        context.set("dataset", result);
        return new StepResult(true, op + " by '" + groupBy + "' → " + result.size() + " groups");
    }

    private double parseNum(String s) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) { return 0; }
    }

    private String formatNum(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
