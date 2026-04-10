package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Extract step — opens a CSV file and stores a lazy Stream of rows in context.
 *
 * The file reader stays open until the stream is consumed and closed by a
 * downstream terminal step (AggregateStep or SaveOutputStep). This avoids
 * loading the entire file into heap at once.
 *
 * Reads the file path from step config ("file") or from context input ("file").
 * Stores the stream under context key "dataset".
 */
public class ReadCsvStep implements Step {

    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object filePath = config.getOrDefault("file", context.get("file"));
        if (filePath == null) {
            return new StepResult(false, "No 'file' specified in config or input");
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()));
            String headerLine = reader.readLine();
            if (headerLine == null) {
                reader.close();
                return new StepResult(false, "CSV file is empty");
            }

            String[] headers = headerLine.split(",", -1);
            for (int i = 0; i < headers.length; i++) headers[i] = unquote(headers[i].trim());

            Stream<Map<String, String>> stream = reader.lines()
                    .filter(line -> !line.isBlank())
                    .map(line -> {
                        String[] values = line.split(",", -1);
                        Map<String, String> row = new LinkedHashMap<>();
                        for (int i = 0; i < headers.length; i++) {
                            row.put(headers[i], i < values.length ? unquote(values[i].trim()) : "");
                        }
                        return row;
                    })
                    .onClose(() -> {
                        try { reader.close(); } catch (IOException ignored) {}
                    });

            context.set("dataset", stream);
            return new StepResult(true, "Streaming CSV from " + filePath);
        } catch (Exception e) {
            return new StepResult(false, "CSV read failed: " + e.getMessage());
        }
    }

    private String unquote(String s) {
        if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }
}
