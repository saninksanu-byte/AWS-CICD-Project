package com.awscicd.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class ProjectController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "project", "AWS CI/CD Project",
            "backend", "Spring Boot"
        );
    }

    @GetMapping("/api/project")
    public Map<String, String> project() {
        return Map.of(
            "name", "AWS CI/CD Project",
            "message", "Backend API is running successfully"
        );
    }
}
