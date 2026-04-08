package com.flowstate.execution;

import com.flowstate.execution.observer.ExecutionListener;
import com.flowstate.model.Connection;
import com.flowstate.model.NodeType;
import com.flowstate.model.Workflow;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ExecutionEngine {

    private static final Logger log = LoggerFactory.getLogger(ExecutionEngine.class);

    private final List<ExecutionListener> listeners;

    public ExecutionEngine(List<ExecutionListener> listeners) {
        this.listeners = listeners != null ? listeners : Collections.emptyList();
    }

    public ExecutionResult execute(Workflow workflow, WorkflowContext context) {
        log.info("Starting execution of workflow id={}", workflow.getId());
        
        listeners.forEach(l -> l.onWorkflowStarted(workflow.getId()));

        ExecutionResult.Builder resultBuilder = ExecutionResult.builder(workflow.getId());

        // Build adjacency lookup: sourceNodeId → list of outgoing connections
        Map<String, List<Connection>> adjacency = buildAdjacency(workflow);

        // Build node lookup: nodeId → INode
        Map<String, INode> nodeMap = buildNodeMap(workflow);

        // Entry points are all TRIGGER-type nodes
        List<INode> triggers = workflow.getNodes().stream()
                .filter(n -> n.getType() == NodeType.TRIGGER)
                .toList();

        if (triggers.isEmpty()) {
            log.warn("Workflow id={} has no TRIGGER nodes — nothing to execute", workflow.getId());
            ExecutionResult failedResult = resultBuilder.failed("No TRIGGER node found in workflow.").build();
            listeners.forEach(l -> l.onWorkflowCompleted(workflow.getId(), false));
            return failedResult;
        }

        Set<String> visited = new LinkedHashSet<>();

        for (INode trigger : triggers) {
            traverseBFS(trigger, nodeMap, adjacency, context, resultBuilder, visited, workflow.getId());
        }

        ExecutionResult result = resultBuilder.build();
        log.info("Finished execution of workflow id={} success={}", workflow.getId(), result.isSuccess());
        
        listeners.forEach(l -> l.onWorkflowCompleted(workflow.getId(), result.isSuccess()));
        
        return result;
    }

    private void traverseBFS(
            INode startNode,
            Map<String, INode> nodeMap,
            Map<String, List<Connection>> adjacency,
            WorkflowContext context,
            ExecutionResult.Builder resultBuilder,
            Set<String> visited,
            String workflowId) {

        Queue<INode> queue = new ArrayDeque<>();
        queue.add(startNode);

        while (!queue.isEmpty()) {
            INode current = queue.poll();
            String nodeId = current.getId();

            if (visited.contains(nodeId)) {
                log.debug("Skipping already-visited node id={}", nodeId);
                continue;
            }
            visited.add(nodeId);

            NodeCommand command = new NodeCommandImpl(current, context);
            NodeResult nodeResult = executeCommand(command);
            resultBuilder.addNodeResult(nodeId, nodeResult);

            listeners.forEach(l -> l.onNodeExecuted(workflowId, current, nodeResult));

            if (!nodeResult.isSuccess()) {
                log.error("Node id={} failed: {}", nodeId, nodeResult.getMessage());
            }

            List<Connection> outgoing = adjacency.getOrDefault(nodeId, Collections.emptyList());
            List<Connection> chosen = chooseConnections(current, nodeResult, outgoing);

            for (Connection conn : chosen) {
                INode nextNode = nodeMap.get(conn.getTargetNodeId());
                if (nextNode != null && !visited.contains(nextNode.getId())) {
                    queue.add(nextNode);
                }
            }
        }
    }

    private List<Connection> chooseConnections(INode node, NodeResult result, List<Connection> outgoing) {
        if (node.getType() != NodeType.LOGIC || outgoing.isEmpty()) {
            return outgoing;
        }

        // If no outgoing edge has a label, treat them all as unconditional
        boolean anyLabeled = outgoing.stream()
                .anyMatch(c -> c.getConditionLabel() != null && !c.getConditionLabel().isBlank());
        if (!anyLabeled) {
            return outgoing;
        }

        // Only follow edges whose label matches the node's result message
        String conditionLabel = result.getMessage();
        List<Connection> matched = outgoing.stream()
                .filter(c -> conditionLabel != null && conditionLabel.equalsIgnoreCase(c.getConditionLabel()))
                .toList();

        log.debug("Node id={} LOGIC result '{}' matched {} edge(s)", node.getId(), conditionLabel, matched.size());
        return matched; // empty list = no further traversal on this branch
    }

    private NodeResult executeCommand(NodeCommand command) {
        try {
            log.debug("Executing node id={}", command.getNodeId());
            return command.execute();
        } catch (Exception ex) {
            log.error("Unexpected error executing node id={}: {}", command.getNodeId(), ex.getMessage(), ex);
            return new NodeResult(false, "Unexpected error: " + ex.getMessage());
        }
    }

    private Map<String, List<Connection>> buildAdjacency(Workflow workflow) {
        Map<String, List<Connection>> map = new HashMap<>();
        for (Connection conn : workflow.getConnections()) {
            map.computeIfAbsent(conn.getSourceNodeId(), k -> new ArrayList<>()).add(conn);
        }
        return map;
    }

    private Map<String, INode> buildNodeMap(Workflow workflow) {
        Map<String, INode> map = new HashMap<>();
        for (INode node : workflow.getNodes()) {
            map.put(node.getId(), node);
        }
        return map;
    }
}

