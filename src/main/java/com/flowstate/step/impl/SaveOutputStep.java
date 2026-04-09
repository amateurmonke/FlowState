package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Load step — inserts the dataset into a MySQL table AND writes a CSV file.
 *
 * Auto-creates the SQL table if it doesn't exist (VARCHAR columns).
 * The CSV is written to the same directory as the source file when possible,
 * or the system temp directory otherwise.
 *
 * Config keys:
 *   - table   : target SQL table name (default "etl_output")
 *   - csvFile : output CSV path (default "<table>.csv" in system temp dir)
 */
public class SaveOutputStep implements Step {

    private static final Logger log = LoggerFactory.getLogger(SaveOutputStep.class);
    private final JdbcTemplate jdbc;

    public SaveOutputStep(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @SuppressWarnings("unchecked")
    @Override
    public StepResult execute(WorkflowContext context, Map<String, Object> config) {
        Object raw = context.get("dataset");
        if (!(raw instanceof List)) {
            return new StepResult(false, "No dataset in context");
        }

        List<Map<String, String>> data = (List<Map<String, String>>) raw;
        if (data.isEmpty()) {
            return new StepResult(true, "Dataset is empty — nothing to save");
        }

        String table = (String) config.getOrDefault("table", "etl_output");
        if (!table.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            return new StepResult(false, "Invalid table name: " + table);
        }

        List<String> cols = List.copyOf(data.get(0).keySet());

        // ── SQL ───────────────────────────────────────────────────────────────
        String ddl = "CREATE TABLE IF NOT EXISTS `" + table + "` ("
                + cols.stream().map(c -> "`" + c + "` VARCHAR(255)").collect(Collectors.joining(", "))
                + ")";
        jdbc.execute(ddl);

        String sql = "INSERT INTO `" + table + "` ("
                + cols.stream().map(c -> "`" + c + "`").collect(Collectors.joining(", "))
                + ") VALUES ("
                + cols.stream().map(c -> "?").collect(Collectors.joining(", "))
                + ")";
        for (Map<String, String> row : data) {
            jdbc.update(sql, cols.stream().map(row::get).toArray());
        }

        // ── CSV ───────────────────────────────────────────────────────────────
        String defaultCsvPath = System.getProperty("java.io.tmpdir") + "/" + table + ".csv";
        String csvPath = (String) config.getOrDefault("csvFile", defaultCsvPath);
        String csvResult;

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvPath))) {
            writer.println(String.join(",", cols));
            for (Map<String, String> row : data) {
                writer.println(cols.stream().map(row::get).collect(Collectors.joining(",")));
            }
            csvResult = "CSV → " + csvPath;
            log.info("Wrote {} rows to CSV: {}", data.size(), csvPath);
        } catch (Exception e) {
            csvResult = "CSV write failed: " + e.getMessage();
            log.warn("CSV write failed: {}", e.getMessage());
        }

        log.info("Saved {} rows to SQL table '{}'", data.size(), table);
        return new StepResult(true,
                "Saved " + data.size() + " rows — SQL table '" + table + "', " + csvResult);
    }
}
