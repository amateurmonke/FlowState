package com.flowstate.service;

import com.flowstate.dto.AddConnectionRequest;
import com.flowstate.dto.AddNodeRequest;
import com.flowstate.dto.CreateWorkflowRequest;
import com.flowstate.factory.NodeFactory;
import com.flowstate.model.Connection;
import com.flowstate.model.Workflow;
import com.flowstate.model.WorkflowNode;
import com.flowstate.node.INode;
import com.flowstate.repository.WorkflowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

@Service
@Transactional
public class WorkflowService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowService.class);

    private final NodeFactory nodeFactory;
    private final WorkflowRepository workflowRepository;

    public WorkflowService(NodeFactory nodeFactory, WorkflowRepository workflowRepository) {
        this.nodeFactory = nodeFactory;
        this.workflowRepository = workflowRepository;
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Collection<Workflow> getAllWorkflows() {
        return workflowRepository.findAll()
                .stream()
                .map(this::reconstructNodes)
                .toList();
    }

    @Transactional(readOnly = true)
    public Workflow getWorkflow(String workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + workflowId));
        return reconstructNodes(workflow);
    }

    // ── Commands ──────────────────────────────────────────────────────────────

    public Workflow createWorkflow(CreateWorkflowRequest request) {
        String id = UUID.randomUUID().toString();
        Workflow workflow = new Workflow(id, request.getName());
        workflowRepository.save(workflow);
        log.info("Created workflow id={} name={}", id, request.getName());
        return workflow;
    }

    public Workflow addNode(String workflowId, AddNodeRequest request) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + workflowId));

        // Persist node metadata
        WorkflowNode wn = new WorkflowNode(request.getNodeId(), request.getType(), request.getConfig());
        workflow.addWorkflowNode(wn);
        workflowRepository.save(workflow);

        log.info("Added node id={} type={} to workflow id={}", request.getNodeId(), request.getType(), workflowId);
        return reconstructNodes(workflow);
    }

    public Workflow addConnection(String workflowId, AddConnectionRequest request) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + workflowId));

        if (!workflow.hasNode(request.getSourceNodeId())) {
            throw new IllegalArgumentException("Source node not found: " + request.getSourceNodeId());
        }
        if (!workflow.hasNode(request.getTargetNodeId())) {
            throw new IllegalArgumentException("Target node not found: " + request.getTargetNodeId());
        }

        Connection connection = new Connection(
                request.getSourceNodeId(),
                request.getTargetNodeId(),
                request.getConditionLabel()
        );
        workflow.addConnection(connection);
        workflowRepository.save(workflow);

        log.info("Added connection {}→{} in workflow id={}", request.getSourceNodeId(), request.getTargetNodeId(), workflowId);
        return reconstructNodes(workflow);
    }

    // ── Deletes ───────────────────────────────────────────────────────────────

    public void deleteWorkflow(String workflowId) {
        if (!workflowRepository.existsById(workflowId)) {
            throw new IllegalArgumentException("Workflow not found: " + workflowId);
        }
        workflowRepository.deleteById(workflowId);
        log.info("Deleted workflow id={}", workflowId);
    }

    public void deleteNode(String workflowId, String nodeId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + workflowId));

        boolean removed = workflow.getWorkflowNodes().removeIf(n -> n.getNodeId().equals(nodeId));
        if (!removed) {
            throw new IllegalArgumentException("Node not found: " + nodeId);
        }
        // Remove any connections that reference this node
        workflow.getConnections().removeIf(c ->
                c.getSourceNodeId().equals(nodeId) || c.getTargetNodeId().equals(nodeId));

        workflowRepository.save(workflow);
        log.info("Deleted node id={} from workflow id={}", nodeId, workflowId);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Rebuilds the transient {@code List<INode>} from the persistent
     * {@code WorkflowNode} records using the NodeFactory.
     * This keeps the execution engine agnostic of persistence.
     */
    private Workflow reconstructNodes(Workflow workflow) {
        for (WorkflowNode wn : workflow.getWorkflowNodes()) {
            INode node = nodeFactory.createNode(wn.getNodeId(), wn.getType(), wn.getConfig());
            workflow.addNode(node);
        }
        return workflow;
    }
}
