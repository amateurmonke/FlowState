package com.flowstate.node.decorator;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;

/**
 * Abstract Decorator for INode (Structural - Decorator Pattern).
 *
 * Wraps any INode and delegates all calls to it by default. Subclasses
 * override only the methods they need to augment, leaving the wrapped node's
 * behaviour intact. This lets cross-cutting concerns (logging, retry, metrics)
 * be composed around any node without modifying the node itself.
 */
public abstract class NodeDecorator implements INode {

    protected final INode wrapped;

    protected NodeDecorator(INode wrapped) {
        if (wrapped == null) throw new IllegalArgumentException("Wrapped node must not be null");
        this.wrapped = wrapped;
    }

    @Override
    public NodeResult execute(WorkflowContext context) {
        return wrapped.execute(context);
    }

    @Override
    public String getId() {
        return wrapped.getId();
    }

    @Override
    public NodeType getType() {
        return wrapped.getType();
    }
}
