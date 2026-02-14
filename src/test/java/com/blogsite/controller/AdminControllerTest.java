package com.blogsite.controller;

import com.blogsite.entity.Post;
import com.blogsite.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void setUp() {
        postRepository.deleteAll();
    }

    @Test
    void shouldRedirectToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/admin"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAccessDashboardWhenAuthenticated() throws Exception {
        mockMvc.perform(get("/admin"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldShowFlaggedPosts() throws Exception {
        Post flagged = new Post();
        flagged.setTitle("Flagged Post");
        flagged.setContent("This post has been flagged for review.");
        flagged.setFlagged(true);
        postRepository.save(flagged);

        mockMvc.perform(get("/admin").param("filter", "flagged"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("filter", "flagged"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldTogglePostVisibility() throws Exception {
        Post post = new Post();
        post.setTitle("Test Post");
        post.setContent("This post will have its visibility toggled.");
        post = postRepository.save(post);

        mockMvc.perform(post("/admin/post/" + post.getId() + "/toggle-hidden")
                .with(csrf()))
            .andExpect(status().is3xxRedirection());

        Post updated = postRepository.findById(post.getId()).orElseThrow();
        assert updated.isHidden();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldClearFlag() throws Exception {
        Post post = new Post();
        post.setTitle("Flagged Post");
        post.setContent("This post is flagged and flag will be cleared.");
        post.setFlagged(true);
        post = postRepository.save(post);

        mockMvc.perform(post("/admin/post/" + post.getId() + "/clear-flag")
                .with(csrf()))
            .andExpect(status().is3xxRedirection());

        Post updated = postRepository.findById(post.getId()).orElseThrow();
        assert !updated.isFlagged();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeletePostFromAdmin() throws Exception {
        Post post = new Post();
        post.setTitle("To Delete");
        post.setContent("This post will be deleted from admin panel.");
        post = postRepository.save(post);

        mockMvc.perform(post("/admin/post/" + post.getId() + "/delete")
                .with(csrf()))
            .andExpect(status().is3xxRedirection());

        assert postRepository.findById(post.getId()).isEmpty();
    }
}
