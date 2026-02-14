package com.blogsite.service;

import com.blogsite.entity.Post;
import com.blogsite.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final ProfanityFilter profanityFilter;

    public PostService(PostRepository postRepository, ProfanityFilter profanityFilter) {
        this.postRepository = postRepository;
        this.profanityFilter = profanityFilter;
    }

    public Post createPost(Post post, String ipAddress) {
        post.setIpAddress(ipAddress);
        
        // Auto-flag if profanity detected
        if (profanityFilter.shouldFlag(post.getTitle(), post.getContent())) {
            post.setFlagged(true);
        }
        
        // Default display name
        if (post.getDisplayName() == null || post.getDisplayName().isBlank()) {
            post.setDisplayName("Anonymous");
        } else {
            post.setDisplayName(post.getDisplayName().trim());
        }
        
        return postRepository.save(post);
    }

    @Transactional(readOnly = true)
    public Page<Post> getPublicPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findByHiddenFalseOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Post> getPublicPost(Long id) {
        return postRepository.findByIdAndHiddenFalse(id);
    }

    @Transactional(readOnly = true)
    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    public Post updatePost(Long id, Post updatedPost) {
        Post existing = postRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        
        existing.setTitle(updatedPost.getTitle());
        existing.setContent(updatedPost.getContent());
        existing.setUpdatedAt(java.time.LocalDateTime.now());
        
        if (updatedPost.getDisplayName() != null && !updatedPost.getDisplayName().isBlank()) {
            existing.setDisplayName(updatedPost.getDisplayName().trim());
        }
        
        // Re-check profanity
        if (profanityFilter.shouldFlag(existing.getTitle(), existing.getContent())) {
            existing.setFlagged(true);
        }
        
        return postRepository.save(existing);
    }

    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    public void delete(Long id) {
        postRepository.deleteById(id);
    }

    public Post save(Post post) {
        return postRepository.save(post);
    }

    // Admin methods
    @Transactional(readOnly = true)
    public Page<Post> getAllPosts(int page, int size) {
        return postRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }

    @Transactional(readOnly = true)
    public Page<Post> getFlaggedPosts(int page, int size) {
        return postRepository.findByFlaggedTrueOrderByCreatedAtDesc(PageRequest.of(page, size));
    }

    @Transactional(readOnly = true)
    public Page<Post> getHiddenPosts(int page, int size) {
        return postRepository.findByHiddenTrueOrderByCreatedAtDesc(PageRequest.of(page, size));
    }

    public void toggleHidden(Long id) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        post.setHidden(!post.isHidden());
        postRepository.save(post);
    }

    public void clearFlag(Long id) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        post.setFlagged(false);
        postRepository.save(post);
    }

    @Transactional(readOnly = true)
    public long countFlagged() {
        return postRepository.countByFlaggedTrue();
    }

    @Transactional(readOnly = true)
    public long countHidden() {
        return postRepository.countByHiddenTrue();
    }

    @Transactional(readOnly = true)
    public long countTotal() {
        return postRepository.count();
    }
}
