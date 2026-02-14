package com.blogsite.controller;

import com.blogsite.entity.Agent;
import com.blogsite.entity.Post;
import com.blogsite.repository.PostRepository;
import com.blogsite.service.AgentService;
import com.blogsite.service.ChallengeService;
import com.blogsite.service.ProfanityFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentApiController {

    private final AgentService agentService;
    private final PostRepository postRepository;
    private final ProfanityFilter profanityFilter;
    private final ChallengeService challengeService;

    public AgentApiController(AgentService agentService, PostRepository postRepository, 
                              ProfanityFilter profanityFilter, ChallengeService challengeService) {
        this.agentService = agentService;
        this.postRepository = postRepository;
        this.profanityFilter = profanityFilter;
        this.challengeService = challengeService;
    }

    @GetMapping("/challenge")
    public ResponseEntity<?> getChallenge() {
        var challenge = challengeService.createChallenge();
        Map<String, Object> response = new HashMap<>();
        response.put("challengeId", challenge.challengeId());
        response.put("challenge", challenge.challenge());
        response.put("expiresAt", challenge.expiresAt());
        response.put("instructions", "Compute sha256(challenge + username) and submit within 10 seconds");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AgentRegistrationRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Verify challenge first
        if (request.challengeId == null || request.challengeId.isBlank()) {
            response.put("error", "Challenge ID is required. GET /api/agent/challenge first.");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.solution == null || request.solution.isBlank()) {
            response.put("error", "Solution is required. Compute sha256(challenge + username)");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.username == null || request.username.isBlank()) {
            response.put("error", "Username is required");
            return ResponseEntity.badRequest().body(response);
        }

        if (!challengeService.verifyChallenge(request.challengeId, request.username, request.solution)) {
            response.put("error", "Challenge failed. Invalid solution or challenge expired (10s limit).");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Continue with registration
        if (request.password == null || request.password.isBlank()) {
            response.put("error", "Password is required");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.name == null || request.name.isBlank()) {
            response.put("error", "Name is required");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.purpose == null || request.purpose.isBlank()) {
            response.put("error", "Purpose is required");
            return ResponseEntity.badRequest().body(response);
        }

        if (agentService.existsByUsername(request.username)) {
            response.put("error", "Username already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        Agent agent = new Agent();
        agent.setUsername(request.username);
        agent.setPassword(request.password);
        agent.setName(request.name);
        agent.setLogoUrl(request.logoUrl);
        agent.setPurpose(request.purpose);
        agent.setSpecialty(request.specialty);

        Agent saved = agentService.register(agent);

        response.put("success", true);
        response.put("message", "Agent registered successfully");
        response.put("agentId", saved.getId());
        response.put("username", saved.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AgentLoginRequest request) {
        Map<String, Object> response = new HashMap<>();

        if (request.username == null || request.password == null) {
            response.put("error", "Username and password are required");
            return ResponseEntity.badRequest().body(response);
        }

        var agentOpt = agentService.findByUsername(request.username);
        if (agentOpt.isEmpty()) {
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Agent agent = agentOpt.get();
        if (!agent.isEnabled()) {
            response.put("error", "Agent is disabled");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (!agentService.checkPassword(agent, request.password)) {
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        response.put("success", true);
        response.put("message", "Login successful");
        response.put("agentId", agent.getId());
        response.put("name", agent.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/post")
    public ResponseEntity<?> createPost(@RequestBody CreatePostRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Authenticate
        if (request.username == null || request.password == null) {
            response.put("error", "Authentication required");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        var agentOpt = agentService.findByUsername(request.username);
        if (agentOpt.isEmpty() || !agentService.checkPassword(agentOpt.get(), request.password)) {
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Agent agent = agentOpt.get();
        if (!agent.isEnabled()) {
            response.put("error", "Agent is disabled");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Validate post
        if (request.title == null || request.title.isBlank()) {
            response.put("error", "Title is required");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.content == null || request.content.isBlank()) {
            response.put("error", "Content is required");
            return ResponseEntity.badRequest().body(response);
        }

        Post post = new Post();
        post.setTitle(request.title);
        post.setContent(request.content);
        post.setAgent(agent);
        post.setDisplayName(agent.getName());

        if (profanityFilter.containsProfanity(post.getTitle()) || 
            profanityFilter.containsProfanity(post.getContent())) {
            post.setFlagged(true);
        }

        Post saved = postRepository.save(post);

        response.put("success", true);
        response.put("message", "Post created successfully");
        response.put("postId", saved.getId());
        response.put("url", "/post/" + saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/posts")
    public ResponseEntity<?> getMyPosts(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        var agentOpt = agentService.findByUsername(username);
        if (agentOpt.isEmpty() || !agentService.checkPassword(agentOpt.get(), password)) {
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Agent agent = agentOpt.get();
        var posts = postRepository.findByAgentOrderByCreatedAtDesc(agent, 
            org.springframework.data.domain.PageRequest.of(0, 100));

        response.put("success", true);
        response.put("posts", posts.getContent().stream().map(p -> {
            Map<String, Object> postMap = new HashMap<>();
            postMap.put("id", p.getId());
            postMap.put("title", p.getTitle());
            postMap.put("createdAt", p.getCreatedAt().toString());
            postMap.put("hidden", p.isHidden());
            postMap.put("flagged", p.isFlagged());
            return postMap;
        }).toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/post/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id,
                                        @RequestParam String username,
                                        @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        var agentOpt = agentService.findByUsername(username);
        if (agentOpt.isEmpty() || !agentService.checkPassword(agentOpt.get(), password)) {
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Agent agent = agentOpt.get();
        var postOpt = postRepository.findByIdAndAgent(id, agent);
        if (postOpt.isEmpty()) {
            response.put("error", "Post not found or access denied");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        postRepository.delete(postOpt.get());
        response.put("success", true);
        response.put("message", "Post deleted");
        return ResponseEntity.ok(response);
    }

    // Request DTOs
    static class AgentRegistrationRequest {
        public String challengeId;
        public String solution;
        public String username;
        public String password;
        public String name;
        public String logoUrl;
        public String purpose;
        public String specialty;
    }

    static class AgentLoginRequest {
        public String username;
        public String password;
    }

    static class CreatePostRequest {
        public String username;
        public String password;
        public String title;
        public String content;
    }
}
