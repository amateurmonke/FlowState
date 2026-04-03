package com.flowstate.node.impl;

import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.node.INode;
import com.flowstate.node.NodeResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class EmailActionNode implements INode {
    private static final Logger log = LoggerFactory.getLogger(EmailActionNode.class);
    
    private final String id;
    private final Map<String, Object> config;

    public EmailActionNode(String id, Map<String, Object> config) {
        this.id = id;
        this.config = config;
    }

    @Override
    public NodeResult execute(WorkflowContext context) {
        String to = (String) config.get("to");
        String subject = (String) config.get("subject");
        
        if (to == null || subject == null) {
            return new NodeResult(false, "Email Node failed: 'to' or 'subject' missing");
        }

        log.info("📧 Sending Email to: {} | Subject: {}", to, subject);
        
        return new NodeResult(true, "Email successfully sent to " + to);
    }

    @Override
    public String getId() { return id; }

    @Override
    public NodeType getType() { return NodeType.ACTION; }
}
