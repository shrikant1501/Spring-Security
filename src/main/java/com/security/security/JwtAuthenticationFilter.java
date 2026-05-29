package com.security.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter - Phase 4
 * 
 * This filter intercepts every HTTP request to:
 * 1. Extract JWT token from Authorization header
 * 2. Validate the token
 * 3. Extract username from token
 * 4. Load user details
 * 5. Set authentication in SecurityContext
 * 
 * Think of this as a "Security Checkpoint" that checks
 * every request for a valid JWT token before allowing access.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;

    /**
     * Constructor injection to avoid circular dependency
     *
     * @param jwtTokenProvider JWT token provider
     * @param userDetailsService User details service
     */
    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
                                   UserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Main filter method that processes each request
     * 
     * Process:
     * 1. Extract JWT token from Authorization header
     * 2. If token exists and is valid:
     *    - Extract username
     *    - Load user details
     *    - Create authentication
     *    - Set in SecurityContext
     * 3. Continue filter chain
     * 
     * @param request HTTP request
     * @param response HTTP response
     * @param filterChain Chain of filters
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            // Step 1: Extract JWT token from request
            String jwt = getJwtFromRequest(request);

            // Step 2: Validate token and process if valid
            if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
                
                // Step 3: Extract username from token
                String username = jwtTokenProvider.getUsernameFromToken(jwt);

                // Step 4: Load user details from database/memory
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Step 5: Create authentication object
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,                    // Principal (user)
                                null,                          // Credentials (not needed for JWT)
                                userDetails.getAuthorities()   // Roles/permissions
                        );

                // Step 6: Set additional details (IP address, session ID, etc.)
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Step 7: Set authentication in SecurityContext
                // This makes the user authenticated for this request
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                System.out.println("JWT Authentication successful for user: " + username);
            }

        } catch (Exception e) {
            // Log error but don't stop the filter chain
            // Request will continue but user won't be authenticated
            System.err.println("Cannot set user authentication: " + e.getMessage());
        }

        // Step 8: Continue with the filter chain
        // Pass request to next filter or controller
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header
     * 
     * Expected header format:
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     * 
     * Process:
     * 1. Get Authorization header
     * 2. Check if it starts with "Bearer "
     * 3. Extract token (remove "Bearer " prefix)
     * 
     * @param request HTTP request
     * @return JWT token string or null if not found
     * 
     * Example:
     * Input: "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * Output: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // Get Authorization header
        String bearerToken = request.getHeader("Authorization");

        // Check if header exists and starts with "Bearer "
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // Extract token (remove "Bearer " prefix - 7 characters)
            return bearerToken.substring(7);
        }

        // No valid token found
        return null;
    }
}

// Made with Bob
