package com.flowstate.service;

import com.flowstate.dto.AddConnectionRequest;
import com.flowstate.dto.AddNodeRequest;
import com.flowstate.dto.CreateWorkflowRequest;
import com.flowstate.factory.NodeFactory;
import com.flowstate.model.Connection;
import com.flowstate.model.Workflow;
import com.flowstate.node.INode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class WorkflowService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowService.class);

    private final NodeFactory nodeFactory;
    private final Map<String, Workflow> store = new HashMap<>();

    public WorkflowService(NodeFactory nodeFactory) {
        this.nodeFactory = nodeFactory;
    }

    public java.util.Collection<Workflow> getAllWorkflows() {
        return store.values();
    }

    public Workflow createWorkflow(CreateWorkflowRequest request) {
        String id = UUID.randomUUID().toString();
        Workflow workflow = new Workflow(id, request.getName());
        store.put(id, workflow);
        log.info("Created workflow id={} name={}", id, request.getName());
        return workflow;
    }

    public Workflow getWorkflow(String workflowId) {
        Workflow workflow = store.get(workflowId);
        if (workflow == null) {
            throw new IllegalArgumentException("Workflow not found: " + workflowId);
        }
        return workflow;
    }

    public Workflow addNode(String workflowId, AddNodeRequest request) {
        Workflow workflow = getWorkflow(workflowId);
        INode node = nodeFactory.createNode(request.getNodeId(), request.getType(), request.getConfig());
        workflow.addNode(node);
        log.info("Added node id={} type={} to workflow id={}", request.getNodeId(), request.getType(), workflowId);
        return workflow;
    }

    public Workflow addConnection(String workflowId, AddConnectionRequest request) {
        Workflow workflow = getWorkflow(workflowId);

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
        log.info("Added connection {}→{} in workflow id={}", request.getSourceNodeId(), request.getTargetNodeId(), workflowId);
        return workflow;
    }
}
