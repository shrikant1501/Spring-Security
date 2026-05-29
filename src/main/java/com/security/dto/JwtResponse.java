package com.security.dto;

/**
 * JWT Response DTO - Phase 4
 * 
 * Data Transfer Object for JWT authentication response
 * Contains the JWT token and token type
 * 
 * Returned by AuthController after successful authentication
 */
public class JwtResponse {
    
    private String token;
    private String type = "Bearer";
    private String username;

    /**
     * Default constructor
     */
    public JwtResponse() {
    }

    /**
     * Constructor with token
     * 
     * @param token JWT access token
     */
    public JwtResponse(String token) {
        this.token = token;
    }

    /**
     * Constructor with token and username
     * 
     * @param token JWT access token
     * @param username Username of authenticated user
     */
    public JwtResponse(String token, String username) {
        this.token = token;
        this.username = username;
    }

    /**
     * Get JWT token
     * 
     * @return JWT token
     */
    public String getToken() {
        return token;
    }

    /**
     * Set JWT token
     * 
     * @param token JWT token
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Get token type (always "Bearer")
     * 
     * @return token type
     */
    public String getType() {
        return type;
    }

    /**
     * Set token type
     * 
     * @param type Token type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Get username
     * 
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Set username
     * 
     * @param username Username of authenticated user
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "JwtResponse{" +
                "token='" + token + '\'' +
                ", type='" + type + '\'' +
                ", username='" + username + '\'' +
                '}';
    }
}

// Made with Bob
