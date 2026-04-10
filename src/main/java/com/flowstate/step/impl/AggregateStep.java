package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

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
        if (!(raw instanceof Stream) && !(raw instanceof List)) {
            return new StepResult(false, "No dataset in context");
        }

        String groupBy = (String) config.get("groupBy");
        String op = ((String) config.getOrDefault("operation", "COUNT")).toUpperCase();
        String field = (String) config.get("field");

        if (groupBy == null) {
            return new StepResult(false, "Aggregate requires 'groupBy' in config");
        }
        if ((op.equals("SUM") || op.equals("AVG")) && field == null) {
            return new StepResult(false, "Aggregate " + op + " requires 'field' in config");
        }

        // Accumulate running sum+count per group — never stores original rows
        // acc[0] = sum, acc[1] = count
        Map<String, double[]> accumulators = new LinkedHashMap<>();
        Stream<Map<String, String>> stream = raw instanceof Stream
                ? (Stream<Map<String, String>>) raw
                : ((List<Map<String, String>>) raw).stream();

        try (stream) {
            stream.forEach(row -> {
                String key = row.getOrDefault(groupBy, "");
                double[] acc = accumulators.computeIfAbsent(key, k -> new double[]{0.0, 0.0});
                acc[1]++;
                if (field != null) acc[0] += parseNum(row.get(field));
            });
        }

        List<Map<String, String>> result = new ArrayList<>();
        for (var entry : accumulators.entrySet()) {
            Map<String, String> outRow = new LinkedHashMap<>();
            outRow.put(groupBy, entry.getKey());
            double[] acc = entry.getValue();
            outRow.put(op.toLowerCase(), switch (op) {
                case "SUM" -> formatNum(acc[0]);
                case "AVG" -> formatNum(acc[1] > 0 ? acc[0] / acc[1] : 0);
                default    -> String.valueOf((long) acc[1]); // COUNT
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
