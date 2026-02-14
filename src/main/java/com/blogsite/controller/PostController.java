package com.blogsite.controller;

import com.blogsite.entity.Post;
import com.blogsite.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Post> posts = postService.getPublicPosts(page, 10);
        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", page);
        return "home";
    }

    @GetMapping("/post/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        return postService.getPublicPost(id)
            .map(post -> {
                model.addAttribute("post", post);
                return "post/view";
            })
            .orElse("redirect:/");
    }
}
