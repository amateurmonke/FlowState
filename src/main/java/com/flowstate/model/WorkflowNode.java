package com.flowstate.model;

import com.flowstate.converter.MapToJsonConverter;
import jakarta.persistence.*;

import java.util.Collections;
import java.util.Map;

/**
 * JPA entity that persists node metadata (id, type, config) for a workflow.
 * The runtime {@link com.flowstate.node.INode} polymorphic objects are
 * reconstructed from these records on load using the NodeFactory.
 *
 * Uses a surrogate UUID primary key so that node IDs don't collide across
 * different workflows.
 */
@Entity
@Table(name = "workflow_nodes")
public class WorkflowNode {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Application-level node identifier (e.g. "node1", "send-email"). */
    @Column(name = "node_id", nullable = false)
    private String nodeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NodeType type;

    /**
     * Node configuration serialised as JSON.
     * The {@link MapToJsonConverter} handles the serialisation/deserialisation.
     */
    @Convert(converter = MapToJsonConverter.class)
    @Column(columnDefinition = "TEXT")
    private Map<String, Object> config;

    protected WorkflowNode() {}

    public WorkflowNode(String nodeId, NodeType type, Map<String, Object> config) {
        this.nodeId = nodeId;
        this.type = type;
        this.config = config != null ? config : Collections.emptyMap();
    }

    public String getId()     { return id; }
    public String getNodeId() { return nodeId; }
    public NodeType getType() { return type; }
    public Map<String, Object> getConfig() { return config; }
}
