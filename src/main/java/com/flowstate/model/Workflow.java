package com.flowstate.model;

import com.flowstate.node.INode;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a workflow definition stored in MySQL.
 *
 * Persistence strategy:
 * <ul>
 *   <li>{@code workflowNodes} – stores node metadata (id, type, JSON config)
 *       so nodes can be reconstructed into {@link INode} objects on load.</li>
 *   <li>{@code connections} – stores the directed edges between nodes.</li>
 *   <li>{@code nodes} – {@code @Transient}, holds live {@link INode} instances
 *       used by the execution engine at runtime; rebuilt by the service layer
 *       after each DB load.</li>
 * </ul>
 *
 * GRASP Creator: Workflow creates and holds its own nodes and connections.
 */
@Entity
@Table(name = "workflows")
public class Workflow {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    /** Persistent node metadata – cascades all operations, owns the FK column. */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "workflow_id", nullable = false)
    private List<WorkflowNode> workflowNodes = new ArrayList<>();

    /** Persistent connections between nodes. */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "workflow_id", nullable = false)
    private List<Connection> connections = new ArrayList<>();

    /**
     * Runtime-only node instances. Not persisted – rebuilt by
     * {@link com.flowstate.service.WorkflowService} using the NodeFactory
     * after every DB load.
     */
    @Transient
    private List<INode> nodes = new ArrayList<>();

    /** Required by JPA. */
    protected Workflow() {}

    public Workflow(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // ── Mutation helpers ──────────────────────────────────────────────────────

    /** Adds a persistent node record (called by the service before saving). */
    public void addWorkflowNode(WorkflowNode wn) {
        workflowNodes.add(wn);
    }

    /** Adds a live runtime node (used during execution). */
    public void addNode(INode node) {
        nodes.add(node);
    }

    public void addConnection(Connection connection) {
        connections.add(connection);
    }

    /**
     * Checks whether a node with the given id exists in this workflow.
     * Checks the persistent {@code workflowNodes} list (always populated)
     * rather than the transient list so validation works before runtime
     * reconstruction.
     */
    public boolean hasNode(String nodeId) {
        return workflowNodes.stream().anyMatch(n -> n.getNodeId().equals(nodeId));
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public String getId()                        { return id; }
    public String getName()                      { return name; }
    public List<WorkflowNode> getWorkflowNodes() { return workflowNodes; }
    public List<INode> getNodes()                { return nodes; }
    public List<Connection> getConnections()     { return connections; }
}
