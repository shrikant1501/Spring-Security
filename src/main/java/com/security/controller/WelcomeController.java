package com.security.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple REST Controller to test our application
 * This controller has public endpoints (no security yet)
 */
@RestController
@RequestMapping("/api")
public class WelcomeController {

    /**
     * Public endpoint - accessible to everyone
     * @return Welcome message
     */
    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome to Spring Security Learning Project! 🚀";
    }

    /**
     * Public endpoint - returns application info
     * @return Application information
     */
    @GetMapping("/info")
    public String info() {
        return "This is a simple Spring Boot application. We will add security step by step.";
    }

    /**
     * Public endpoint - health check
     * @return Health status
     */
    @GetMapping("/health")
    public String health() {
        return "Application is running! ✅";
    }
}

// Made with Bob
