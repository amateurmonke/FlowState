package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Transform step — filters rows by a field condition.
 *
 * Config keys:
 *   - field    : column name to test
 *   - operator : >, <, >=, <=, =, !=, contains
 *   - value    : value to compare against
 */
public class FilterStep implements Step {

    @SuppressWarnings("unchecked")
    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object raw = context.get("dataset");

        String field = (String) config.get("field");
        String operator = (String) config.get("operator");
        String value = config.get("value").toString();

        if (field == null || operator == null) {
            return new StepResult(false, "Filter requires 'field', 'operator', and 'value' in config");
        }

        if (raw instanceof Stream) {
            Stream<Map<String, String>> stream = (Stream<Map<String, String>>) raw;
            context.set("dataset",
                    stream.filter(row -> compare(row.getOrDefault(field, ""), operator, value)));
            return new StepResult(true, "Filter staged (streaming): " + field + " " + operator + " " + value);
        }

        if (!(raw instanceof List)) {
            return new StepResult(false, "No dataset in context");
        }

        List<Map<String, String>> data = (List<Map<String, String>>) raw;
        int before = data.size();

        List<Map<String, String>> filtered = data.stream()
                .filter(row -> compare(row.getOrDefault(field, ""), operator, value))
                .toList();

        context.set("dataset", filtered);
        return new StepResult(true, "Filtered: " + filtered.size() + "/" + before + " rows kept");
    }

    private boolean compare(String actual, String op, String target) {
        try {
            double a = Double.parseDouble(actual);
            double b = Double.parseDouble(target);
            return switch (op) {
                case ">", "gt"   -> a > b;
                case "<", "lt"   -> a < b;
                case ">=", "gte" -> a >= b;
                case "<=", "lte" -> a <= b;
                case "=", "=="   -> a == b;
                case "!="        -> a != b;
                default          -> actual.equalsIgnoreCase(target);
            };
        } catch (NumberFormatException e) {
            return switch (op) {
                case "=", "=="   -> actual.equalsIgnoreCase(target);
                case "!="        -> !actual.equalsIgnoreCase(target);
                case "contains"  -> actual.toLowerCase().contains(target.toLowerCase());
                default          -> false;
            };
        }
    }
}
