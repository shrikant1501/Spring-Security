package com.security.config;

import com.security.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Custom Security Configuration - Phase 4 (JWT)
 *
 * Updated for JWT authentication:
 * 1. Stateless session management (no server-side sessions)
 * 2. JWT authentication filter added to filter chain
 * 3. CSRF disabled (not needed for stateless JWT)
 * 4. Public endpoints for authentication
 * 5. Custom users with roles (kept from Phase 3)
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
    /**
     * Configure the Security Filter Chain for JWT
     *
     * Key changes from Phase 3:
     * - Removed form login (using JWT instead)
     * - Added stateless session management
     * - Disabled CSRF (not needed for JWT)
     * - Added JWT filter to chain
     * - Public endpoints for authentication
     *
     * @param http HttpSecurity object to configure
     * @return SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
            // Disable CSRF - not needed for stateless JWT authentication
            .csrf(csrf -> csrf.disable())
            
            // Configure session management - STATELESS for JWT
            // No server-side sessions, token contains all information
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers("/api/auth/**").permitAll()  // Login endpoint
                .requestMatchers("/api/welcome").permitAll()   // Public welcome
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            
            // Add JWT filter before UsernamePasswordAuthenticationFilter
            // This filter will intercept requests and validate JWT tokens
            .addFilterBefore(jwtAuthenticationFilter,
                           UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Authentication Manager Bean
     *
     * Required for authenticating users during login
     * Used by AuthController to validate username/password
     *
     * @param authenticationConfiguration Spring's authentication configuration
     * @return AuthenticationManager
     * @throws Exception if configuration fails
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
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


