package com.flowstate.model;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * POJO parsed from the JSON workflow definition.
 * Extra JSON properties (e.g. groupBy, field, table) are captured into the config map
 * via {@code @JsonAnySetter}, keeping this class generic for any step type.
 *
 * GRASP Information Expert: StepDefinition knows its own dependencies and config.
 */
public class StepDefinition {

    private String name;
    private String action;

    @JsonProperty("depends_on")
    private List<String> dependsOn = new ArrayList<>();

    private Map<String, Object> config = new LinkedHashMap<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public List<String> getDependsOn() { return dependsOn; }
    public void setDependsOn(List<String> dependsOn) { this.dependsOn = dependsOn; }

    public Map<String, Object> getConfig() { return config; }

    @JsonAnySetter
    public void addConfig(String key, Object value) { config.put(key, value); }
}
