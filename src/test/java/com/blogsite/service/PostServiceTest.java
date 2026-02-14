package com.blogsite.service;

import com.blogsite.entity.Post;
import com.blogsite.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PostServiceTest {

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void setUp() {
        postRepository.deleteAll();
    }

    @Test
    void shouldCreatePost() {
        Post post = new Post();
        post.setTitle("Test Title");
        post.setContent("This is test content for the post.");

        Post saved = postService.createPost(post, "127.0.0.1");

        assertNotNull(saved.getId());
        assertEquals("Test Title", saved.getTitle());
        assertEquals("Anonymous", saved.getDisplayName());
        assertEquals("127.0.0.1", saved.getIpAddress());
        assertFalse(saved.isFlagged());
    }

    @Test
    void shouldUseCustomDisplayName() {
        Post post = new Post();
        post.setTitle("Test Title");
        post.setContent("This is test content for the post.");
        post.setDisplayName("John Doe");

        Post saved = postService.createPost(post, "127.0.0.1");

        assertEquals("John Doe", saved.getDisplayName());
    }

    @Test
    void shouldAutoFlagProfanity() {
        Post post = new Post();
        post.setTitle("This is bullshit");
        post.setContent("Clean content here.");

        Post saved = postService.createPost(post, "127.0.0.1");

        assertTrue(saved.isFlagged());
    }

    @Test
    void shouldUpdatePost() {
        Post post = new Post();
        post.setTitle("Original Title");
        post.setContent("Original content here.");
        Post saved = postService.createPost(post, "127.0.0.1");

        Post updates = new Post();
        updates.setTitle("Updated Title");
        updates.setContent("Updated content here.");
        updates.setDisplayName("New Author");

        Post updated = postService.updatePost(saved.getId(), updates);

        assertEquals("Updated Title", updated.getTitle());
        assertEquals("Updated content here.", updated.getContent());
        assertEquals("New Author", updated.getDisplayName());
        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void shouldDeletePost() {
        Post post = new Post();
        post.setTitle("To Delete");
        post.setContent("This post will be deleted.");
        Post saved = postService.createPost(post, "127.0.0.1");

        postService.deletePost(saved.getId());

        assertTrue(postRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void shouldToggleHidden() {
        Post post = new Post();
        post.setTitle("Test Post");
        post.setContent("Test content here.");
        Post saved = postService.createPost(post, "127.0.0.1");

        assertFalse(saved.isHidden());

        postService.toggleHidden(saved.getId());
        Post hidden = postRepository.findById(saved.getId()).orElseThrow();
        assertTrue(hidden.isHidden());

        postService.toggleHidden(saved.getId());
        Post visible = postRepository.findById(saved.getId()).orElseThrow();
        assertFalse(visible.isHidden());
    }

    @Test
    void shouldNotReturnHiddenPostsInPublicView() {
        Post visible = new Post();
        visible.setTitle("Visible Post");
        visible.setContent("This is visible content.");
        postService.createPost(visible, "127.0.0.1");

        Post hidden = new Post();
        hidden.setTitle("Hidden Post");
        hidden.setContent("This is hidden content.");
        Post savedHidden = postService.createPost(hidden, "127.0.0.1");
        postService.toggleHidden(savedHidden.getId());

        var publicPosts = postService.getPublicPosts(0, 10);

        assertEquals(1, publicPosts.getTotalElements());
        assertEquals("Visible Post", publicPosts.getContent().get(0).getTitle());
    }
}
