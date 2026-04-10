package com.flowstate.controller;

import com.flowstate.model.Workflow;
import com.flowstate.service.WorkflowService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Thymeleaf UI controller (View layer of MVC).
 *
 * Two pages:
 *   - index.html    → list workflows, create new one (admin only)
 *   - workflow.html → view definition, run pipeline, see results
 *
 * Admin access is gated by a session flag set on successful password entry.
 */
@Controller
public class ViewController {

    private final WorkflowService service;

    @Value("${app.admin.password}")
    private String adminPassword;

    public ViewController(WorkflowService service) {
        this.service = service;
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }

    // ── Home ─────────────────────────────────────────────────────────────────

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("workflows", service.findAll());
        model.addAttribute("isAdmin", isAdmin(session));
        return "index";
    }

    // ── Login / Logout ───────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false, defaultValue = "/") String next,
                            Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String password,
                        @RequestParam(required = false, defaultValue = "/") String next,
                        HttpSession session,
                        RedirectAttributes ra) {
        if (adminPassword.equals(password)) {
            session.setAttribute("isAdmin", true);
            return "redirect:" + next;
        }
        ra.addFlashAttribute("error", "Incorrect password.");
        return "redirect:/login?next=" + next;
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ── Create Workflow (admin only) ─────────────────────────────────────────

    @PostMapping("/workflows")
    public String create(@RequestParam String name,
                         @RequestParam String definition,
                         HttpSession session,
                         RedirectAttributes ra) {
        if (!isAdmin(session)) {
            return "redirect:/login?next=/";
        }
        try {
            String id = name.toLowerCase().replaceAll("[^a-z0-9]+", "-");
            service.save(new Workflow(id, name, definition));
            return "redirect:/workflows/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    // ── View / Run / Edit / Delete ───────────────────────────────────────────

    @GetMapping("/workflows/{id}")
    public String view(@PathVariable String id, Model model, HttpSession session) {
        model.addAttribute("workflow", service.findById(id));
        model.addAttribute("isAdmin", isAdmin(session));
        return "workflow";
    }

    @PostMapping("/workflows/{id}/run")
    public String run(@PathVariable String id, Model model, HttpSession session) {
        model.addAttribute("workflow", service.findById(id));
        model.addAttribute("result", service.execute(id));
        model.addAttribute("isAdmin", isAdmin(session));
        return "workflow";
    }

    @PostMapping("/workflows/{id}/edit")
    public String edit(@PathVariable String id,
                       @RequestParam String definition,
                       HttpSession session,
                       RedirectAttributes ra) {
        if (!isAdmin(session)) {
            return "redirect:/login?next=/workflows/" + id;
        }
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
    public String delete(@PathVariable String id, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login?next=/";
        }
        service.delete(id);
        return "redirect:/";
    }
}
