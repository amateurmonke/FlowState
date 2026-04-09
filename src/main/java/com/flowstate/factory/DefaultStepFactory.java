package com.flowstate.factory;

import com.flowstate.step.Step;
import com.flowstate.step.impl.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Concrete factory (Creational — Factory Pattern).
 *
 * Maps action names from the workflow JSON to Step strategy instances.
 * JdbcTemplate is injected by Spring and forwarded to steps that need DB access.
 *
 * GRASP Creator: this class aggregates the knowledge needed to build each step.
 */
@Component
public class DefaultStepFactory implements StepFactory {

    private final Map<String, Step> steps;

    public DefaultStepFactory(JdbcTemplate jdbc) {
        this.steps = Map.of(
                "read_csv",     new ReadCsvStep(),
                "remove_nulls", new RemoveNullsStep(),
                "filter",       new FilterStep(),
                "aggregate",    new AggregateStep(),
                "save_output",  new SaveOutputStep(jdbc)
        );
    }

    @Override
    public Step create(String action) {
        Step step = steps.get(action);
        if (step == null) {
            throw new IllegalArgumentException("Unknown action: '" + action
                    + "'. Available: " + steps.keySet());
        }
        return step;
    }
}
