package com.flowstate.step.impl;

import com.flowstate.model.StepResult;
import com.flowstate.model.WorkflowContext;
import com.flowstate.step.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
        if (raw instanceof Stream) {
            return saveStream((Stream<Map<String, String>>) raw, config);
        }
        if (raw instanceof List) {
            return saveList((List<Map<String, String>>) raw, config);
        }
        return new StepResult(false, "No dataset in context");
    }

    private StepResult saveStream(Stream<Map<String, String>> stream, Map<String, Object> config) {
        String table = (String) config.getOrDefault("table", "etl_output");
        if (!table.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            stream.close();
            return new StepResult(false, "Invalid table name: " + table);
        }

        String defaultCsvPath = System.getProperty("java.io.tmpdir") + "/" + table + ".csv";
        String csvPath = (String) config.getOrDefault("csvFile", defaultCsvPath);

        long rowCount = 0;
        String csvResult;
        String[] sqlHolder = {null};
        List<String>[] colsHolder = new List[1];

        try (stream; PrintWriter writer = new PrintWriter(new FileWriter(csvPath))) {
            Iterator<Map<String, String>> it = stream.iterator();

            if (!it.hasNext()) {
                return new StepResult(true, "Dataset is empty — nothing to save");
            }

            // First row — derive schema and create table
            Map<String, String> firstRow = it.next();
            List<String> cols = List.copyOf(firstRow.keySet());
            colsHolder[0] = cols;

            String ddl = "CREATE TABLE IF NOT EXISTS `" + table + "` ("
                    + cols.stream().map(c -> "`" + c + "` VARCHAR(255)").collect(Collectors.joining(", "))
                    + ")";
            jdbc.execute(ddl);

            sqlHolder[0] = "INSERT INTO `" + table + "` ("
                    + cols.stream().map(c -> "`" + c + "`").collect(Collectors.joining(", "))
                    + ") VALUES ("
                    + cols.stream().map(c -> "?").collect(Collectors.joining(", "))
                    + ")";

            writer.println(String.join(",", cols));

            // Process rows — batch SQL inserts every 500 rows
            List<Object[]> batch = new ArrayList<>();
            batch.add(cols.stream().map(firstRow::get).toArray());
            writer.println(cols.stream().map(firstRow::get).collect(Collectors.joining(",")));
            rowCount++;

            while (it.hasNext()) {
                Map<String, String> row = it.next();
                batch.add(cols.stream().map(row::get).toArray());
                writer.println(cols.stream().map(row::get).collect(Collectors.joining(",")));
                rowCount++;
                if (batch.size() >= 500) {
                    jdbc.batchUpdate(sqlHolder[0], batch);
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
                jdbc.batchUpdate(sqlHolder[0], batch);
            }

            csvResult = "CSV → " + csvPath;
            log.info("Wrote {} rows to CSV: {}", rowCount, csvPath);
        } catch (Exception e) {
            csvResult = "CSV write failed: " + e.getMessage();
            log.warn("CSV write failed: {}", e.getMessage());
        }

        log.info("Saved {} rows to SQL table '{}'", rowCount, table);
        return new StepResult(true, "Saved " + rowCount + " rows — SQL table '" + table + "', " + csvResult);
    }

    private StepResult saveList(List<Map<String, String>> data, Map<String, Object> config) {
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

        List<Object[]> batch = new ArrayList<>();
        for (Map<String, String> row : data) {
            batch.add(cols.stream().map(row::get).toArray());
            if (batch.size() >= 500) {
                jdbc.batchUpdate(sql, batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            jdbc.batchUpdate(sql, batch);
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
