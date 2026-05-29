package com.security.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT Token Provider - Phase 4
 * 
 * This class handles all JWT token operations:
 * 1. Generate JWT tokens when user logs in
 * 2. Validate JWT tokens on each request
 * 3. Extract username from JWT tokens
 * 
 * Think of this as a "Token Factory and Validator"
 */
@Component
public class JwtTokenProvider {

    /**
     * Secret key for signing JWT tokens
     * 
     * IMPORTANT: In production, this should be:
     * - Stored in environment variable
     * - At least 256 bits (32 characters)
     * - Never committed to version control
     * 
     * For learning, we're using a hardcoded value
     */
    @Value("${jwt.secret:mySecretKeyForJWTTokenGenerationAndValidation123456789}")
    private String jwtSecret;

    /**
     * Token expiration time in milliseconds
     * 
     * Current: 3600000 ms = 1 hour
     * 
     * Common values:
     * - 15 minutes = 900000 ms (high security)
     * - 1 hour = 3600000 ms (balanced)
     * - 24 hours = 86400000 ms (convenience)
     */
    @Value("${jwt.expiration:3600000}")
    private long jwtExpirationMs;

    /**
     * Generate JWT token for a user
     * 
     * Process:
     * 1. Get current time
     * 2. Calculate expiration time (now + 1 hour)
     * 3. Build JWT with username, timestamps, and signature
     * 4. Return token as string
     * 
     * @param username The username to include in token
     * @return JWT token string
     * 
     * Example output:
     * "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(username)              // Who is this token for?
                .issuedAt(now)                  // When was it created?
                .expiration(expiryDate)         // When does it expire?
                .signWith(getSigningKey())      // Sign with secret key
                .compact();                     // Build the token string
    }

    /**
     * Extract username from JWT token
     * 
     * Process:
     * 1. Parse the token using secret key
     * 2. Verify signature (throws exception if invalid)
     * 3. Extract claims (payload data)
     * 4. Get subject (username)
     * 
     * @param token JWT token string
     * @return Username from token
     * @throws JwtException if token is invalid
     * 
     * Example:
     * Input: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * Output: "user"
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())     // Use same key to verify
                .build()
                .parseSignedClaims(token)        // Parse and verify token
                .getPayload();                   // Get the payload

        return claims.getSubject();              // Extract username
    }

    /**
     * Validate JWT token
     * 
     * Checks:
     * 1. Signature is valid (not tampered)
     * 2. Token is not expired
     * 3. Token format is correct
     * 4. Token is not null/empty
     * 
     * @param token JWT token string
     * @return true if token is valid, false otherwise
     * 
     * Example:
     * Valid token → returns true
     * Expired token → returns false
     * Tampered token → returns false
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);   // This throws exception if invalid
            return true;                         // If no exception, token is valid
        } catch (JwtException e) {
            System.err.println("JWT validation error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("JWT claims string is empty: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get signing key from secret
     * 
     * Converts the secret string to a cryptographic Key object
     * needed by the JWT library for signing and verification
     * 
     * @return Key object for signing/verifying tokens
     */
    private SecretKey getSigningKey() {
        // For HS256, we need at least 256 bits (32 bytes)
        // Convert secret string to bytes and create HMAC key
        byte[] keyBytes = jwtSecret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Get token expiration time in milliseconds
     * 
     * Useful for:
     * - Displaying expiration time to user
     * - Calculating refresh token timing
     * - Logging and monitoring
     * 
     * @return Expiration time in milliseconds
     */
    public long getExpirationMs() {
        return jwtExpirationMs;
    }
}

// Made with Bob
