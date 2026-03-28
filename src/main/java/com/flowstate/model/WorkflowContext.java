package com.flowstate.model;

import java.util.HashMap;
import java.util.Map;

// Placeholder context passed during workflow execution (used by other team members)
public class WorkflowContext {
    private final Map<String, Object> data = new HashMap<>();

    public void set(String key, Object value) {
        data.put(key, value);
    }

    public Object get(String key) {
        return data.get(key);
    }

    public Map<String, Object> getData() {
        return data;
    }
}
