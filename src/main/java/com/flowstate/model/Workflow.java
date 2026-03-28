package com.flowstate.model;

import com.flowstate.node.INode;

import java.util.ArrayList;
import java.util.List;

// GRASP Creator: Workflow creates and holds its own nodes and connections
public class Workflow {
    private String id;
    private String name;
    private List<INode> nodes = new ArrayList<>();
    private List<Connection> connections = new ArrayList<>();

    public Workflow(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addNode(INode node) {
        nodes.add(node);
    }

    public void addConnection(Connection connection) {
        connections.add(connection);
    }

    public boolean hasNode(String nodeId) {
        return nodes.stream().anyMatch(n -> n.getId().equals(nodeId));
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<INode> getNodes() { return nodes; }
    public List<Connection> getConnections() { return connections; }
}
