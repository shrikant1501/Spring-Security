package com.security.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * User Controller - Phase 3
 * 
 * This controller demonstrates endpoints accessible to authenticated users.
 * Different endpoints have different role requirements.
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    /**
     * Endpoint accessible to any authenticated user
     * 
     * @return User profile message
     */
    @GetMapping("/profile")
    public String userProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        String roles = auth.getAuthorities().toString();
        
        return String.format("👤 User Profile\nUsername: %s\nRoles: %s", username, roles);
    }

    /**
     * Endpoint accessible to users with USER or ADMIN role
     * 
     * @return Dashboard message
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String userDashboard() {
        return "📊 User Dashboard - Available to USER and ADMIN roles";
    }

    /**
     * Endpoint accessible to users with USER or ADMIN role
     * 
     * @return Settings message
     */
    @GetMapping("/settings")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String userSettings() {
        return "⚙️ User Settings - Manage your preferences";
    }

    /**
     * Endpoint to demonstrate current user information
     * 
     * @return Current user info
     */
    @GetMapping("/whoami")
    public String whoAmI() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return String.format("You are logged in as: %s with authorities: %s", 
                           auth.getName(), 
                           auth.getAuthorities());
    }
}

// Made with Bob
