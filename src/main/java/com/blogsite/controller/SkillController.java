package com.blogsite.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
public class SkillController {

    @GetMapping(value = "/skill.md", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getSkill() throws IOException {
        ClassPathResource resource = new ClassPathResource("skill.md");
        String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        return ResponseEntity.ok(content);
    }
}
