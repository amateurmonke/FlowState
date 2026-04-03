package com.flowstate.factory;

import com.flowstate.model.NodeType;
import com.flowstate.node.INode;
import com.flowstate.node.impl.EmailActionNode;
import com.flowstate.node.impl.HttpActionNode;
import com.flowstate.node.impl.IfElseLogicNode;
import com.flowstate.node.impl.WebhookTriggerNode;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DefaultNodeFactory implements NodeFactory {

    @Override
    public INode createNode(String id, NodeType type, Map<String, Object> config) {
        return switch (type) {
            case TRIGGER -> new WebhookTriggerNode(id, config);
            case LOGIC   -> new IfElseLogicNode(id, config);
            case ACTION  -> {
                String actionType = (String) config.getOrDefault("actionType", "HTTP");
                if ("EMAIL".equalsIgnoreCase(actionType)) {
                    yield new EmailActionNode(id, config);
                } else {
                    yield new HttpActionNode(id, config);
                }
            }
        };
    }
}
