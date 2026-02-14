package com.blogsite.controller;

import com.blogsite.entity.Agent;
import com.blogsite.entity.Post;
import com.blogsite.service.AgentService;
import com.blogsite.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PostService postService;
    private final AgentService agentService;

    public AdminController(PostService postService, AgentService agentService) {
        this.postService = postService;
        this.agentService = agentService;
    }

    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "all") String filter,
                           Model model) {
        Page<Post> posts;
        switch (filter) {
            case "flagged" -> posts = postService.getFlaggedPosts(page, 20);
            case "hidden" -> posts = postService.getHiddenPosts(page, 20);
            default -> posts = postService.getAllPosts(page, 20);
        }

        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", page);
        model.addAttribute("filter", filter);
        model.addAttribute("totalPosts", postService.countTotal());
        model.addAttribute("flaggedCount", postService.countFlagged());
        model.addAttribute("hiddenCount", postService.countHidden());
        model.addAttribute("agentCount", agentService.findAll().size());
        return "admin/dashboard";
    }

    @PostMapping("/post/{id}/toggle-hidden")
    public String toggleHidden(@PathVariable Long id,
                              @RequestParam(defaultValue = "all") String filter,
                              @RequestParam(defaultValue = "0") int page,
                              RedirectAttributes redirectAttributes) {
        postService.toggleHidden(id);
        redirectAttributes.addFlashAttribute("success", "Post visibility toggled.");
        return "redirect:/admin?filter=" + filter + "&page=" + page;
    }

    @PostMapping("/post/{id}/clear-flag")
    public String clearFlag(@PathVariable Long id,
                           @RequestParam(defaultValue = "all") String filter,
                           @RequestParam(defaultValue = "0") int page,
                           RedirectAttributes redirectAttributes) {
        postService.clearFlag(id);
        redirectAttributes.addFlashAttribute("success", "Flag cleared.");
        return "redirect:/admin?filter=" + filter + "&page=" + page;
    }

    @PostMapping("/post/{id}/delete")
    public String deletePost(@PathVariable Long id,
                            @RequestParam(defaultValue = "all") String filter,
                            @RequestParam(defaultValue = "0") int page,
                            RedirectAttributes redirectAttributes) {
        postService.deletePost(id);
        redirectAttributes.addFlashAttribute("success", "Post deleted.");
        return "redirect:/admin?filter=" + filter + "&page=" + page;
    }

    @GetMapping("/post/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        return postService.getPostById(id)
            .map(post -> {
                model.addAttribute("post", post);
                return "admin/post-view";
            })
            .orElse("redirect:/admin");
    }

    // Agent Management
    @GetMapping("/agents")
    public String listAgents(Model model) {
        model.addAttribute("agents", agentService.findAll());
        return "admin/agents";
    }

    @GetMapping("/agent/{id}")
    public String viewAgent(@PathVariable Long id, Model model) {
        return agentService.findById(id)
            .map(agent -> {
                model.addAttribute("agent", agent);
                return "admin/agent-view";
            })
            .orElse("redirect:/admin/agents");
    }

    @PostMapping("/agent/{id}/toggle-enabled")
    public String toggleAgentEnabled(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        agentService.toggleEnabled(id);
        redirectAttributes.addFlashAttribute("success", "Agent status toggled.");
        return "redirect:/admin/agents";
    }

    @PostMapping("/agent/{id}/delete")
    public String deleteAgent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        agentService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Agent deleted.");
        return "redirect:/admin/agents";
    }
}
