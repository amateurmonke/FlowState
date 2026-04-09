package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Extract step — reads a CSV file and stores rows as a dataset in context.
 *
 * Reads the file path from step config ("file") or from context input ("file").
 * Stores the parsed rows under context key "dataset".
 */
public class ReadCsvStep implements Step {

    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object filePath = config.getOrDefault("file", context.get("file"));
        if (filePath == null) {
            return new StepResult(false, "No 'file' specified in config or input");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath.toString()))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return new StepResult(false, "CSV file is empty");
            }

            String[] headers = headerLine.split(",", -1);
            for (int i = 0; i < headers.length; i++) headers[i] = headers[i].trim();

            List<Map<String, String>> rows = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] values = line.split(",", -1);
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    row.put(headers[i], i < values.length ? values[i].trim() : "");
                }
                rows.add(row);
            }

            context.set("dataset", rows);
            return new StepResult(true, "Read " + rows.size() + " rows from " + filePath);
        } catch (Exception e) {
            return new StepResult(false, "CSV read failed: " + e.getMessage());
        }
    }
}
