package com.security.controller;

import com.security.dto.JwtResponse;
import com.security.dto.LoginRequest;
import com.security.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller - Phase 4
 * 
 * Handles authentication requests and JWT token generation
 * 
 * Endpoints:
 * - POST /api/auth/login - Authenticate user and return JWT token
 * 
 * This is a public endpoint (configured in SecurityConfig)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * Login endpoint
     * 
     * Authenticates user credentials and returns JWT token
     * 
     * Request body example:
     * {
     *   "username": "admin",
     *   "password": "admin123"
     * }
     * 
     * Success response (200 OK):
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "type": "Bearer",
     *   "username": "admin"
     * }
     * 
     * Error response (401 Unauthorized):
     * {
     *   "error": "Invalid username or password"
     * }
     * 
     * @param loginRequest Login credentials (username and password)
     * @return ResponseEntity with JWT token or error message
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            // Step 1: Create authentication token from credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Step 2: Set authentication in SecurityContext
            // This is optional for stateless JWT, but good practice
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Step 3: Generate JWT token
            String jwt = jwtTokenProvider.generateToken(authentication.getName());

            // Step 4: Create and return response
            JwtResponse jwtResponse = new JwtResponse(jwt, loginRequest.getUsername());
            
            return ResponseEntity.ok(jwtResponse);

        } catch (BadCredentialsException e) {
            // Handle invalid credentials
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            
        } catch (AuthenticationException e) {
            // Handle other authentication errors
            Map<String, String> error = new HashMap<>();
            error.put("error", "Authentication failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    /**
     * Test endpoint to verify auth controller is working
     * 
     * @return Simple message
     */
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Auth Controller is working!");
    }
}

// Made with Bob
