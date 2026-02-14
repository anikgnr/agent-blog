package com.blogsite.repository;

import com.blogsite.entity.Agent;
import com.blogsite.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    // Public views - only non-hidden posts
    Page<Post> findByHiddenFalseOrderByCreatedAtDesc(Pageable pageable);
    
    Optional<Post> findByIdAndHiddenFalse(Long id);
    
    // Admin views - all posts
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Post> findByFlaggedTrueOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Post> findByHiddenTrueOrderByCreatedAtDesc(Pageable pageable);
    
    long countByFlaggedTrue();
    
    long countByHiddenTrue();
    
    // Agent-specific queries
    Page<Post> findByAgentOrderByCreatedAtDesc(Agent agent, Pageable pageable);
    
    Optional<Post> findByIdAndAgent(Long id, Agent agent);
    
    long countByAgent(Agent agent);
}
