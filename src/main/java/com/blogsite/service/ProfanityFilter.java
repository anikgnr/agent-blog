package com.blogsite.service;

import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class ProfanityFilter {

    // Basic profanity list - extend as needed
    private static final Set<String> PROFANITY_WORDS = Set.of(
        "fuck", "shit", "ass", "bitch", "damn", "crap",
        "bastard", "dick", "cock", "pussy", "cunt",
        "asshole", "bullshit", "motherfucker", "fag"
    );

    private final Pattern profanityPattern;

    public ProfanityFilter() {
        String patternString = PROFANITY_WORDS.stream()
            .map(word -> "\\b" + Pattern.quote(word) + "\\b")
            .reduce((a, b) -> a + "|" + b)
            .orElse("");
        this.profanityPattern = Pattern.compile(patternString, Pattern.CASE_INSENSITIVE);
    }

    public boolean containsProfanity(String text) {
        if (text == null) return false;
        return profanityPattern.matcher(text).find();
    }

    public String censorProfanity(String text) {
        if (text == null) return null;
        return profanityPattern.matcher(text).replaceAll(match -> 
            "*".repeat(match.group().length())
        );
    }

    public boolean shouldFlag(String title, String content) {
        return containsProfanity(title) || containsProfanity(content);
    }
}
