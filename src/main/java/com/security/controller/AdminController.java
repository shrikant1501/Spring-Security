package com.security.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin Controller - Phase 3
 * 
 * This controller demonstrates role-based access control.
 * Only users with ADMIN role can access these endpoints.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /**
     * Admin-only endpoint
     * Requires ADMIN role to access
     * 
     * @return Admin dashboard message
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminDashboard() {
        return "🔐 Welcome to Admin Dashboard! Only admins can see this.";
    }

    /**
     * Admin-only endpoint for user management
     * 
     * @return User management message
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageUsers() {
        return "👥 User Management Panel - Admin Access Only";
    }

    /**
     * Admin-only endpoint for system settings
     * 
     * @return Settings message
     */
    @GetMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public String systemSettings() {
        return "⚙️ System Settings - Admin Access Required";
    }
}

// Made with Bob
