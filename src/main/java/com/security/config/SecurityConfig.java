package com.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Custom Security Configuration - Phase 3
 * 
 * This class replaces Spring Security's default auto-configuration.
 * Here we define:
 * 1. Custom users with specific passwords
 * 2. Password encoding strategy
 * 3. Which endpoints require authentication
 * 4. Authorization rules
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Enable @PreAuthorize and other method security annotations
public class SecurityConfig {

    /**
     * Configure the Security Filter Chain
     * This defines how HTTP requests should be secured
     * 
     * @param http HttpSecurity object to configure
     * @return SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers("/api/welcome").permitAll()
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            // Enable form-based login
            .formLogin(form -> form
                .permitAll()  // Allow everyone to see the login page
            )
            // Enable logout
            .logout(logout -> logout
                .permitAll()  // Allow everyone to logout
            );

        return http.build();
    }

    /**
     * Define custom users in memory
     * In a real application, users would come from a database
     * 
     * @return UserDetailsService with in-memory users
     */
    @Bean
    public UserDetailsService userDetailsService() {
        // Create user 1: admin with ADMIN role
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN")
                .build();

        // Create user 2: regular user with USER role
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("user123"))
                .roles("USER")
                .build();

        // Create user 3: guest with limited access
        UserDetails guest = User.builder()
                .username("guest")
                .password(passwordEncoder().encode("guest123"))
                .roles("GUEST")
                .build();

        // Return in-memory user details manager with all users
        return new InMemoryUserDetailsManager(admin, user, guest);
    }

    /**
     * Password Encoder Bean
     * BCrypt is a strong hashing algorithm for passwords
     * 
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


