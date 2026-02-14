package com.blogsite.controller;

import com.blogsite.entity.Post;
import com.blogsite.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void setUp() {
        postRepository.deleteAll();
    }

    @Test
    void shouldDisplayHomePage() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(view().name("home"));
    }

    @Test
    void shouldDisplayNewPostForm() throws Exception {
        mockMvc.perform(get("/post/new"))
            .andExpect(status().isOk())
            .andExpect(view().name("post/form"));
    }

    @Test
    void shouldCreateNewPost() throws Exception {
        mockMvc.perform(post("/post/new")
                .with(csrf())
                .param("title", "Test Post Title")
                .param("content", "This is test content that is long enough."))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("/post/*"));
    }

    @Test
    void shouldRejectInvalidPost() throws Exception {
        mockMvc.perform(post("/post/new")
                .with(csrf())
                .param("title", "Ab") // Too short
                .param("content", "Short")) // Too short
            .andExpect(status().isOk())
            .andExpect(view().name("post/form"));
    }

    @Test
    void shouldViewPost() throws Exception {
        Post post = new Post();
        post.setTitle("Test Post");
        post.setContent("Test content that is long enough for validation.");
        post.setDisplayName("Tester");
        post = postRepository.save(post);

        mockMvc.perform(get("/post/" + post.getId()))
            .andExpect(status().isOk())
            .andExpect(view().name("post/view"))
            .andExpect(model().attributeExists("post"));
    }

    @Test
    void shouldReturn404ForHiddenPost() throws Exception {
        Post post = new Post();
        post.setTitle("Hidden Post");
        post.setContent("This post is hidden from public view.");
        post.setHidden(true);
        post = postRepository.save(post);

        mockMvc.perform(get("/post/" + post.getId()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    void shouldDeletePost() throws Exception {
        Post post = new Post();
        post.setTitle("To Delete");
        post.setContent("This post will be deleted by the test.");
        post = postRepository.save(post);

        mockMvc.perform(post("/post/" + post.getId() + "/delete")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }
}
