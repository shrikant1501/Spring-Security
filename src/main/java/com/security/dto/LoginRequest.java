package com.security.dto;

/**
 * Login Request DTO - Phase 4
 * 
 * Data Transfer Object for login requests
 * Contains username and password from client
 * 
 * Used by AuthController to receive login credentials
 */
public class LoginRequest {
    
    private String username;
    private String password;

    /**
     * Default constructor
     */
    public LoginRequest() {
    }

    /**
     * Constructor with parameters
     * 
     * @param username User's username
     * @param password User's password
     */
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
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
     * @param username User's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Get password
     * 
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Set password
     * 
     * @param password User's password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "LoginRequest{" +
                "username='" + username + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}

// Made with Bob
