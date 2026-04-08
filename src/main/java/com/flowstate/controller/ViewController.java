package com.flowstate.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowstate.dto.AddConnectionRequest;
import com.flowstate.dto.AddNodeRequest;
import com.flowstate.dto.CreateWorkflowRequest;
import com.flowstate.execution.ExecutionResult;
import com.flowstate.model.NodeType;
import com.flowstate.model.WorkflowContext;
import com.flowstate.service.ExecutionService;
import com.flowstate.service.WorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
public class ViewController {

    private final WorkflowService workflowService;
    private final ExecutionService executionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ViewController(WorkflowService workflowService, ExecutionService executionService) {
        this.workflowService = workflowService;
        this.executionService = executionService;
    }

    // ── Home: list all workflows ──────────────────────────────────────────────

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("workflows", workflowService.getAllWorkflows());
        return "index";
    }

    // ── Create workflow ───────────────────────────────────────────────────────

    @PostMapping("/ui/workflows")
    public String createWorkflow(@RequestParam String name, RedirectAttributes ra) {
        try {
            CreateWorkflowRequest req = new CreateWorkflowRequest();
            req.setName(name);
            var wf = workflowService.createWorkflow(req);
            return "redirect:/ui/workflows/" + wf.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    // ── Workflow detail ───────────────────────────────────────────────────────

    @GetMapping("/ui/workflows/{id}")
    public String workflowDetail(@PathVariable String id, Model model) {
        model.addAttribute("workflow", workflowService.getWorkflow(id));
        model.addAttribute("nodeTypes", NodeType.values());
        return "workflow";
    }

    // ── Add node ──────────────────────────────────────────────────────────────

    @PostMapping("/ui/workflows/{id}/nodes")
    public String addNode(@PathVariable String id,
                          @RequestParam String nodeId,
                          @RequestParam NodeType type,
                          @RequestParam(defaultValue = "{}") String config,
                          RedirectAttributes ra) {
        try {
            Map<String, Object> configMap = objectMapper.readValue(
                    config.isBlank() ? "{}" : config,
                    new TypeReference<>() {});
            AddNodeRequest req = new AddNodeRequest();
            req.setNodeId(nodeId);
            req.setType(type);
            req.setConfig(configMap);
            workflowService.addNode(id, req);
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Add node failed: " + e.getMessage());
        }
        return "redirect:/ui/workflows/" + id;
    }

    // ── Add connection ────────────────────────────────────────────────────────

    @PostMapping("/ui/workflows/{id}/connections")
    public String addConnection(@PathVariable String id,
                                @RequestParam String sourceNodeId,
                                @RequestParam String targetNodeId,
                                @RequestParam(required = false) String conditionLabel,
                                RedirectAttributes ra) {
        try {
            AddConnectionRequest req = new AddConnectionRequest();
            req.setSourceNodeId(sourceNodeId);
            req.setTargetNodeId(targetNodeId);
            req.setConditionLabel(conditionLabel != null && conditionLabel.isBlank() ? null : conditionLabel);
            workflowService.addConnection(id, req);
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Add connection failed: " + e.getMessage());
        }
        return "redirect:/ui/workflows/" + id;
    }

    // ── Delete workflow ───────────────────────────────────────────────────────

    @PostMapping("/ui/workflows/{id}/delete")
    public String deleteWorkflow(@PathVariable String id, RedirectAttributes ra) {
        try {
            workflowService.deleteWorkflow(id);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    // ── Delete node ───────────────────────────────────────────────────────────

    @PostMapping("/ui/workflows/{id}/nodes/{nodeId}/delete")
    public String deleteNode(@PathVariable String id,
                             @PathVariable String nodeId,
                             RedirectAttributes ra) {
        try {
            workflowService.deleteNode(id, nodeId);
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Delete node failed: " + e.getMessage());
        }
        return "redirect:/ui/workflows/" + id;
    }

    // ── Run page ──────────────────────────────────────────────────────────────

    @GetMapping("/ui/workflows/{id}/run")
    public String runPage(@PathVariable String id, Model model) {
        model.addAttribute("workflow", workflowService.getWorkflow(id));
        return "run";
    }

    @PostMapping("/ui/workflows/{id}/run")
    public String runWorkflow(@PathVariable String id,
                              @RequestParam(defaultValue = "") String contextData,
                              Model model) {
        WorkflowContext ctx = parseContext(contextData);
        ExecutionResult result = executionService.executeWorkflow(id, ctx);
        model.addAttribute("workflow", workflowService.getWorkflow(id));
        model.addAttribute("result", result);
        model.addAttribute("contextData", contextData);
        return "run";
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Parses a simple key=value block (one entry per line) into a WorkflowContext.
     * Blank lines and lines without '=' are skipped.
     */
    private WorkflowContext parseContext(String raw) {
        WorkflowContext ctx = new WorkflowContext();
        if (raw == null || raw.isBlank()) return ctx;
        for (String line : raw.split("\\R")) {
            int eq = line.indexOf('=');
            if (eq > 0) {
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                ctx.set(key, val);
            }
        }
        return ctx;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleError(IllegalArgumentException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("workflows", workflowService.getAllWorkflows());
        return "index";
    }
}
