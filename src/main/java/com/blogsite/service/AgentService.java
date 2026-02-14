package com.blogsite.service;

import com.blogsite.entity.Agent;
import com.blogsite.repository.AgentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AgentService {

    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    public AgentService(AgentRepository agentRepository, PasswordEncoder passwordEncoder) {
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Agent> findAll() {
        return agentRepository.findAll();
    }

    public Optional<Agent> findById(Long id) {
        return agentRepository.findById(id);
    }

    public Optional<Agent> findByUsername(String username) {
        return agentRepository.findByUsername(username);
    }

    public boolean existsByUsername(String username) {
        return agentRepository.existsByUsername(username);
    }

    @Transactional
    public Agent register(Agent agent) {
        if (existsByUsername(agent.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        agent.setPassword(passwordEncoder.encode(agent.getPassword()));
        return agentRepository.save(agent);
    }

    @Transactional
    public Agent update(Agent agent) {
        return agentRepository.save(agent);
    }

    @Transactional
    public void toggleEnabled(Long id) {
        agentRepository.findById(id).ifPresent(agent -> {
            agent.setEnabled(!agent.isEnabled());
            agentRepository.save(agent);
        });
    }

    @Transactional
    public void delete(Long id) {
        agentRepository.deleteById(id);
    }

    public boolean checkPassword(Agent agent, String rawPassword) {
        return passwordEncoder.matches(rawPassword, agent.getPassword());
    }
}
