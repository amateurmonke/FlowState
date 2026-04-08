package com.flowstate.model;

import jakarta.persistence.*;

/**
 * JPA entity representing a directed edge between two nodes in a workflow.
 * A surrogate UUID primary key is used so that source/target node IDs can
 * repeat across different workflows without conflict.
 */
@Entity
@Table(name = "connections")
public class Connection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "source_node_id", nullable = false)
    private String sourceNodeId;

    @Column(name = "target_node_id", nullable = false)
    private String targetNodeId;

    @Column(name = "condition_label")
    private String conditionLabel;

    /** Required by JPA. */
    protected Connection() {}

    public Connection(String sourceNodeId, String targetNodeId, String conditionLabel) {
        this.sourceNodeId = sourceNodeId;
        this.targetNodeId = targetNodeId;
        this.conditionLabel = conditionLabel;
    }

    public String getId()             { return id; }
    public String getSourceNodeId()   { return sourceNodeId; }
    public String getTargetNodeId()   { return targetNodeId; }
    public String getConditionLabel() { return conditionLabel; }
}
