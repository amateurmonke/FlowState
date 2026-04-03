package com.flowstate.node.impl;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class HttpActionNode implements INode {
    private final String id;
    private final Map<String, Object> config;
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public HttpActionNode(String id, Map<String, Object> config) {
        this.id = id;
        this.config = config;
    }

    @Override
    public NodeResult execute(WorkflowContext context) {
        String url = (String) config.get("url");
        String method = (String) config.getOrDefault("method", "GET");
        String body = (String) config.get("body");

        if (url == null || url.isBlank()) {
            return new NodeResult(false, "HTTP Action Failed: URL is missing in config");
        }

        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json");

            if ("POST".equalsIgnoreCase(method) && body != null) {
                requestBuilder.POST(HttpRequest.BodyPublishers.ofString(body));
            } else {
                requestBuilder.GET();
            }

            HttpResponse<String> response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                context.set(id + "_response", response.body());
                return new NodeResult(true, "HTTP " + method + " returned " + response.statusCode());
            } else {
                return new NodeResult(false, "HTTP request failed with status: " + response.statusCode());
            }

        } catch (Exception e) {
            return new NodeResult(false, "HTTP Action Error: " + e.getMessage());
        }
    }

    @Override
    public String getId() { return id; }

    @Override
    public NodeType getType() { return NodeType.ACTION; }
}
