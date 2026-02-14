package com.blogsite.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfanityFilterTest {

    private ProfanityFilter filter;

    @BeforeEach
    void setUp() {
        filter = new ProfanityFilter();
    }

    @Test
    void shouldDetectProfanity() {
        assertTrue(filter.containsProfanity("What the fuck is this?"));
        assertTrue(filter.containsProfanity("This is bullshit"));
        assertTrue(filter.containsProfanity("DAMN it all")); // case insensitive
    }

    @Test
    void shouldNotFlagCleanText() {
        assertFalse(filter.containsProfanity("Hello world"));
        assertFalse(filter.containsProfanity("This is a nice post"));
        assertFalse(filter.containsProfanity(null));
    }

    @Test
    void shouldCensorProfanity() {
        assertEquals("What the **** is this?", filter.censorProfanity("What the fuck is this?"));
        assertEquals("Hello world", filter.censorProfanity("Hello world"));
        assertNull(filter.censorProfanity(null));
    }

    @Test
    void shouldFlagContentWithProfanity() {
        assertTrue(filter.shouldFlag("Clean title", "This is shit"));
        assertTrue(filter.shouldFlag("Fuck this", "Clean content"));
        assertFalse(filter.shouldFlag("Clean title", "Clean content"));
    }
}
