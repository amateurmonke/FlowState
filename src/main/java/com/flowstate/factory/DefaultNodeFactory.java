package com.flowstate.factory;

import com.flowstate.model.NodeType;
import com.flowstate.node.INode;
import com.flowstate.node.decorator.LoggingNodeDecorator;
import com.flowstate.node.impl.EmailActionNode;
import com.flowstate.node.impl.HttpActionNode;
import com.flowstate.node.impl.IfElseLogicNode;
import com.flowstate.node.impl.TransformActionNode;
import com.flowstate.node.impl.WebhookTriggerNode;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DefaultNodeFactory implements NodeFactory {

    /**
     * Creates the concrete node for the given type, then wraps it with a
     * LoggingNodeDecorator (Structural – Decorator Pattern) so that every node
     * produced by this factory is automatically instrumented with timing and
     * outcome logging — without touching the node implementations themselves.
     */
    @Override
    public INode createNode(String id, NodeType type, Map<String, Object> config) {
        INode node = switch (type) {
            case TRIGGER -> new WebhookTriggerNode(id, config);
            case LOGIC   -> new IfElseLogicNode(id, config);
            case ACTION  -> {
                String actionType = (String) config.getOrDefault("actionType", "HTTP");
                yield switch (actionType.toUpperCase()) {
                    case "EMAIL"     -> new EmailActionNode(id, config);
                    case "TRANSFORM" -> new TransformActionNode(id, config);
                    default          -> new HttpActionNode(id, config);
                };
            }
        };
        return new LoggingNodeDecorator(node);
    }
}
