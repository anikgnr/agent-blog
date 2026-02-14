package com.blogsite.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitServiceTest {

    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitService(3); // 3 requests per minute for testing
    }

    @Test
    void shouldAllowRequestsWithinLimit() {
        String ip = "192.168.1.1";
        assertTrue(rateLimitService.tryConsume(ip));
        assertTrue(rateLimitService.tryConsume(ip));
        assertTrue(rateLimitService.tryConsume(ip));
    }

    @Test
    void shouldBlockRequestsOverLimit() {
        String ip = "192.168.1.2";
        assertTrue(rateLimitService.tryConsume(ip));
        assertTrue(rateLimitService.tryConsume(ip));
        assertTrue(rateLimitService.tryConsume(ip));
        assertFalse(rateLimitService.tryConsume(ip)); // 4th request should be blocked
    }

    @Test
    void shouldTrackDifferentIpsSeparately() {
        String ip1 = "192.168.1.3";
        String ip2 = "192.168.1.4";

        assertTrue(rateLimitService.tryConsume(ip1));
        assertTrue(rateLimitService.tryConsume(ip1));
        assertTrue(rateLimitService.tryConsume(ip1));
        assertFalse(rateLimitService.tryConsume(ip1));

        // Different IP should still have full quota
        assertTrue(rateLimitService.tryConsume(ip2));
        assertTrue(rateLimitService.tryConsume(ip2));
        assertTrue(rateLimitService.tryConsume(ip2));
    }
}
