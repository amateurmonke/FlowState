package com.flowstate.controller;

import com.flowstate.model.Workflow;
import com.flowstate.service.WorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Thymeleaf UI controller (View layer of MVC).
 *
 * Two pages:
 *   - index.html  → list workflows, create new one (paste JSON definition)
 *   - workflow.html → view definition, run pipeline, see results
 */
@Controller
public class ViewController {

    private final WorkflowService service;

    public ViewController(WorkflowService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("workflows", service.findAll());
        return "index";
    }

    @PostMapping("/workflows")
    public String create(@RequestParam String name,
                          @RequestParam String definition,
                          RedirectAttributes ra) {
        try {
            String id = name.toLowerCase().replaceAll("[^a-z0-9]+", "-");
            service.save(new Workflow(id, name, definition));
            return "redirect:/workflows/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/workflows/{id}")
    public String view(@PathVariable String id, Model model) {
        model.addAttribute("workflow", service.findById(id));
        return "workflow";
    }

    @PostMapping("/workflows/{id}/run")
    public String run(@PathVariable String id, Model model) {
        model.addAttribute("workflow", service.findById(id));
        model.addAttribute("result", service.execute(id));
        return "workflow";
    }

    @PostMapping("/workflows/{id}/edit")
    public String edit(@PathVariable String id,
                       @RequestParam String definition,
                       RedirectAttributes ra) {
        try {
            Workflow workflow = service.findById(id);
            workflow.setDefinition(definition);
            service.save(workflow);
            ra.addFlashAttribute("success", "Pipeline saved.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/workflows/" + id;
    }

    @PostMapping("/workflows/{id}/delete")
    public String delete(@PathVariable String id) {
        service.delete(id);
        return "redirect:/";
    }
}
