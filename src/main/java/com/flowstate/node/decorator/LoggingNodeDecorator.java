package com.flowstate.node.decorator;

import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete Decorator that adds execution-timing and outcome logging around any
 * INode without altering the node's own logic (Structural - Decorator Pattern).
 *
 * Wrapping happens in DefaultNodeFactory so every node produced by the factory
 * is automatically instrumented.
 */
public class LoggingNodeDecorator extends NodeDecorator {

    private static final Logger log = LoggerFactory.getLogger(LoggingNodeDecorator.class);

    public LoggingNodeDecorator(INode wrapped) {
        super(wrapped);
    }

    @Override
    public NodeResult execute(WorkflowContext context) {
        String nodeId   = wrapped.getId();
        String nodeType = wrapped.getType().name();

        log.info("[NODE START] id={} type={}", nodeId, nodeType);
        long start = System.currentTimeMillis();

        NodeResult result = wrapped.execute(context);

        long elapsed = System.currentTimeMillis() - start;
        if (result.isSuccess()) {
            log.info("[NODE END]   id={} type={} status=SUCCESS elapsed={}ms message={}",
                    nodeId, nodeType, elapsed, result.getMessage());
        } else {
            log.warn("[NODE END]   id={} type={} status=FAILURE elapsed={}ms message={}",
                    nodeId, nodeType, elapsed, result.getMessage());
        }

        return result;
    }
}
