package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Load step — inserts the dataset into a MySQL table and logs it.
 *
 * Auto-creates the table if it doesn't exist (VARCHAR columns, suitable for demos).
 *
 * Config keys:
 *   - table : target table name (default "etl_output")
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

        // Auto-create table
        String ddl = "CREATE TABLE IF NOT EXISTS `" + table + "` ("
                + cols.stream().map(c -> "`" + c + "` VARCHAR(255)").collect(Collectors.joining(", "))
                + ")";
        jdbc.execute(ddl);

        // Insert rows
        String sql = "INSERT INTO `" + table + "` ("
                + cols.stream().map(c -> "`" + c + "`").collect(Collectors.joining(", "))
                + ") VALUES ("
                + cols.stream().map(c -> "?").collect(Collectors.joining(", "))
                + ")";

        for (Map<String, String> row : data) {
            jdbc.update(sql, cols.stream().map(row::get).toArray());
        }

        // Log output for demo visibility
        log.info("Saved {} rows to '{}':", data.size(), table);
        data.forEach(row -> log.info("  {}", row));

        return new StepResult(true, "Saved " + data.size() + " rows to table '" + table + "'");
    }
}
