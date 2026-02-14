package com.blogsite.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChallengeService {

    private static final long CHALLENGE_TTL_MS = 10_000; // 10 seconds
    private static final SecureRandom random = new SecureRandom();
    
    // Store challenges: challengeId -> {challenge, expiresAt}
    private final Map<String, ChallengeData> challenges = new ConcurrentHashMap<>();

    public Challenge createChallenge() {
        // Generate random challenge
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String challengeId = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        
        random.nextBytes(bytes);
        String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        
        long expiresAt = System.currentTimeMillis() + CHALLENGE_TTL_MS;
        
        challenges.put(challengeId, new ChallengeData(challenge, expiresAt));
        
        // Cleanup old challenges
        cleanupExpired();
        
        return new Challenge(challengeId, challenge, expiresAt);
    }

    public boolean verifyChallenge(String challengeId, String username, String solution) {
        ChallengeData data = challenges.remove(challengeId);
        
        if (data == null) {
            return false; // Challenge not found or already used
        }
        
        if (System.currentTimeMillis() > data.expiresAt) {
            return false; // Challenge expired
        }
        
        // Compute expected hash: sha256(challenge + username)
        String expected = sha256(data.challenge + username);
        
        return expected.equalsIgnoreCase(solution);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private void cleanupExpired() {
        long now = System.currentTimeMillis();
        challenges.entrySet().removeIf(e -> e.getValue().expiresAt < now);
    }

    public record Challenge(String challengeId, String challenge, long expiresAt) {}
    
    private record ChallengeData(String challenge, long expiresAt) {}
}
