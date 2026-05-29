# Phase 4: JWT Authentication - Complete Implementation Guide

## 🎯 Overview

This document provides a complete summary of Phase 4, where we implemented JWT (JSON Web Token) authentication in our Spring Security learning project. This replaces the form-based authentication from Phase 3 with a stateless, token-based authentication system.

---

## 📋 Table of Contents

1. [What Changed from Phase 3](#what-changed-from-phase-3)
2. [Complete File Structure](#complete-file-structure)
3. [Step-by-Step Implementation](#step-by-step-implementation)
4. [How JWT Authentication Works](#how-jwt-authentication-works)
5. [Testing the Implementation](#testing-the-implementation)
6. [Key Concepts Learned](#key-concepts-learned)
7. [Comparison: Form-Based vs JWT](#comparison-form-based-vs-jwt)
8. [Interview Questions & Answers](#interview-questions--answers)
9. [Next Steps](#next-steps)

---

## What Changed from Phase 3

### Phase 3 (Form-Based Authentication)
- ✅ Session-based authentication
- ✅ Server stores session data
- ✅ Form login page
- ✅ CSRF protection enabled
- ✅ Stateful (server remembers user)

### Phase 4 (JWT Authentication)
- ✅ Token-based authentication
- ✅ Client stores JWT token
- ✅ REST API login endpoint
- ✅ CSRF protection disabled
- ✅ Stateless (server doesn't store session)

---

## Complete File Structure

```
Spring-Security/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── security/
│       │           ├── config/
│       │           │   └── SecurityConfig.java          [MODIFIED]
│       │           ├── controller/
│       │           │   ├── AdminController.java         [UNCHANGED]
│       │           │   ├── AuthController.java          [NEW]
│       │           │   ├── UserController.java          [UNCHANGED]
│       │           │   └── WelcomeController.java       [UNCHANGED]
│       │           ├── dto/
│       │           │   ├── JwtResponse.java             [NEW]
│       │           │   └── LoginRequest.java            [NEW]
│       │           ├── security/
│       │           │   ├── JwtAuthenticationFilter.java [NEW]
│       │           │   └── JwtTokenProvider.java        [NEW]
│       │           └── SpringSecurityLearningApplication.java
│       └── resources/
│           └── application.properties
├── pom.xml                                              [MODIFIED]
└── Documentation files...
```

---

## Step-by-Step Implementation

### Step 1: Add JWT Dependencies

**File**: `pom.xml`

Added three JWT dependencies:

```xml
<!-- JWT Dependencies -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

**Purpose**:
- `jjwt-api`: Core JWT interfaces and classes
- `jjwt-impl`: Implementation of JWT operations
- `jjwt-jackson`: JSON processing for JWT

---

### Step 2: Create JWT Token Provider

**File**: `src/main/java/com/security/security/JwtTokenProvider.java`

**Key Methods**:

```java
@Component
public class JwtTokenProvider {
    
    @Value("${jwt.secret:mySecretKeyForJWTTokenGenerationAndValidation12345}")
    private String jwtSecret;
    
    @Value("${jwt.expiration:3600000}")
    private long jwtExpiration;
    
    // Generate JWT token
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }
    
    // Extract username from token
    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    
    // Validate token
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

**What It Does**:
- Generates JWT tokens with username, issue time, and expiration
- Validates token signature and expiration
- Extracts username from valid tokens
- Uses HS256 algorithm for signing

---

### Step 3: Create JWT Authentication Filter

**File**: `src/main/java/com/security/security/JwtAuthenticationFilter.java`

**Key Logic**:

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) {
        try {
            // 1. Extract JWT from Authorization header
            String jwt = getJwtFromRequest(request);
            
            // 2. Validate token
            if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
                
                // 3. Extract username
                String username = jwtTokenProvider.getUsernameFromToken(jwt);
                
                // 4. Load user details
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                
                // 5. Create authentication object
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                
                // 6. Set authentication in SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication", e);
        }
        
        // 7. Continue filter chain
        filterChain.doFilter(request, response);
    }
    
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

**What It Does**:
- Intercepts every HTTP request
- Extracts JWT from Authorization header
- Validates token and sets authentication in SecurityContext
- Runs once per request (OncePerRequestFilter)

---

### Step 4: Update Security Configuration

**File**: `src/main/java/com/security/config/SecurityConfig.java`

**Key Changes**:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (not needed for stateless JWT)
            .csrf(csrf -> csrf.disable())
            
            // Configure authorization
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/api/welcome").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            )
            
            // Stateless session management
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Add JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, 
                UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
    
    // UserDetailsService and PasswordEncoder remain same as Phase 3
}
```

**What Changed**:
- ❌ Removed `.formLogin()` configuration
- ❌ Removed `.logout()` configuration
- ✅ Added `.csrf().disable()`
- ✅ Added stateless session management
- ✅ Added JWT filter to filter chain
- ✅ Added AuthenticationManager bean
- ✅ Made `/api/auth/**` public

---

### Step 5: Create Authentication Endpoints

#### 5.1 LoginRequest DTO

**File**: `src/main/java/com/security/dto/LoginRequest.java`

```java
public class LoginRequest {
    private String username;
    private String password;
    
    // Getters and setters
}
```

**Purpose**: Receive login credentials from client

---

#### 5.2 JwtResponse DTO

**File**: `src/main/java/com/security/dto/JwtResponse.java`

```java
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String username;
    
    // Constructors, getters, and setters
}
```

**Purpose**: Return JWT token to client after successful authentication

---

#### 5.3 AuthController

**File**: `src/main/java/com/security/controller/AuthController.java`

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );
            
            // Generate JWT token
            String jwt = jwtTokenProvider.generateToken(authentication.getName());
            
            // Return response
            return ResponseEntity.ok(new JwtResponse(jwt, loginRequest.getUsername()));
            
        } catch (BadCredentialsException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }
}
```

**What It Does**:
- Receives login credentials
- Authenticates using AuthenticationManager
- Generates JWT token on success
- Returns token or error message

---

## How JWT Authentication Works

### Request Flow Diagram

```
Client Request
     |
     v
[1] Extract JWT from Authorization header
     |
     v
[2] Validate JWT signature and expiration
     |
     v
[3] Extract username from JWT
     |
     v
[4] Load user details from UserDetailsService
     |
     v
[5] Create Authentication object
     |
     v
[6] Set in SecurityContext
     |
     v
[7] Continue to Controller
     |
     v
Controller processes request
     |
     v
Response sent to client
```

### Detailed Flow

#### 1. Login Request
```
POST /api/auth/login
Body: {"username": "admin", "password": "admin123"}
```

#### 2. Authentication
- AuthenticationManager validates credentials
- Compares with BCrypt hashed password

#### 3. Token Generation
- JwtTokenProvider creates token
- Token contains: username, issue time, expiration
- Signed with secret key

#### 4. Token Response
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin"
}
```

#### 5. Subsequent Requests
```
GET /api/admin/dashboard
Header: Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

#### 6. Token Validation
- JwtAuthenticationFilter extracts token
- Validates signature and expiration
- Sets authentication in SecurityContext

#### 7. Authorization
- Spring Security checks user roles
- Allows or denies access based on @PreAuthorize

---

## Testing the Implementation

### Test 1: Login as Admin

**Request**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Expected Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcxNjk3MjAwMCwiZXhwIjoxNzE2OTc1NjAwfQ.xxxxx",
  "type": "Bearer",
  "username": "admin"
}
```

---

### Test 2: Access Protected Endpoint

**Request**:
```bash
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Expected Response**:
```
Admin Dashboard - Welcome admin! You have ADMIN role access.
```

---

### Test 3: Invalid Credentials

**Request**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"wrong"}'
```

**Expected Response**:
```json
{
  "error": "Invalid username or password"
}
```

---

### Test 4: No Token

**Request**:
```bash
curl -X GET http://localhost:8080/api/user/profile
```

**Expected Response**: `401 Unauthorized`

---

### Test 5: Role-Based Access

**Request** (User trying to access admin endpoint):
```bash
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

**Expected Response**: `403 Forbidden`

---

## Key Concepts Learned

### 1. JWT Structure

A JWT has three parts separated by dots:

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcxNjk3MjAwMCwiZXhwIjoxNzE2OTc1NjAwfQ.signature
```

- **Header**: Algorithm and token type
- **Payload**: Claims (username, issue time, expiration)
- **Signature**: Verifies token integrity

### 2. Stateless Authentication

**Stateless** means:
- Server doesn't store session data
- All information in JWT token
- Each request is independent
- Scalable (no session storage needed)

**Stateful** (Phase 3):
- Server stores session in memory/database
- Session ID in cookie
- Server must remember user
- Harder to scale

### 3. Token Expiration

- Tokens expire after 1 hour (3600000ms)
- Expired tokens are rejected
- User must login again to get new token
- Prevents indefinite access

### 4. CSRF Protection

- **Disabled** for JWT because:
  - Tokens in Authorization header (not cookies)
  - CSRF attacks target cookies
  - JWT not vulnerable to CSRF

- **Enabled** in Phase 3 because:
  - Session ID in cookie
  - Cookies sent automatically
  - CSRF protection needed

### 5. Filter Chain

Request passes through filters in order:

```
Request
  → JwtAuthenticationFilter (validates JWT)
  → UsernamePasswordAuthenticationFilter
  → FilterSecurityInterceptor (checks authorization)
  → Controller
```

### 6. SecurityContext

- Thread-local storage for authentication
- Set by JwtAuthenticationFilter
- Used by Spring Security for authorization
- Cleared after request completes

---

## Comparison: Form-Based vs JWT

| Aspect | Phase 3 (Form-Based) | Phase 4 (JWT) |
|--------|---------------------|---------------|
| **Authentication** | Form login page | REST API endpoint |
| **Session** | Stateful (server stores) | Stateless (client stores) |
| **Storage** | Server memory/database | Client (localStorage/memory) |
| **Token** | Session ID in cookie | JWT in Authorization header |
| **CSRF** | Enabled (needed) | Disabled (not needed) |
| **Scalability** | Harder (session replication) | Easier (no server state) |
| **Mobile Apps** | Difficult | Easy |
| **Expiration** | Server controls | Token expiration time |
| **Logout** | Server destroys session | Client discards token |
| **Use Case** | Traditional web apps | REST APIs, SPAs, Mobile |

---

## Interview Questions & Answers

### Q1: What is JWT and why use it?

**Answer**: JWT (JSON Web Token) is a compact, URL-safe token format for securely transmitting information between parties. We use it because:
- **Stateless**: Server doesn't need to store session data
- **Scalable**: No session replication needed
- **Cross-domain**: Works across different domains
- **Mobile-friendly**: Easy to use in mobile apps
- **Self-contained**: Token contains all user information

---

### Q2: How does JWT authentication work in Spring Security?

**Answer**: 
1. User sends credentials to `/api/auth/login`
2. AuthenticationManager validates credentials
3. JwtTokenProvider generates signed JWT token
4. Token returned to client
5. Client includes token in Authorization header for subsequent requests
6. JwtAuthenticationFilter validates token and sets authentication
7. Spring Security checks authorization based on user roles

---

### Q3: What's the difference between stateless and stateful authentication?

**Answer**:
- **Stateless (JWT)**: Server doesn't store session. All info in token. Each request independent. Scalable.
- **Stateful (Session)**: Server stores session data. Session ID in cookie. Server must remember user. Harder to scale.

---

### Q4: Why disable CSRF for JWT?

**Answer**: CSRF (Cross-Site Request Forgery) attacks exploit cookies that browsers send automatically. JWT tokens are in Authorization headers, which browsers don't send automatically. Since JWT isn't vulnerable to CSRF, we can disable CSRF protection.

---

### Q5: How do you secure the JWT secret key?

**Answer**:
- Store in environment variables (not in code)
- Use Spring's `@Value` to inject from properties
- Use strong, random secret (minimum 256 bits for HS256)
- Rotate keys periodically
- Never commit secrets to version control

---

### Q6: What happens when JWT token expires?

**Answer**:
1. JwtTokenProvider validates token
2. Detects expiration time has passed
3. Throws JwtException
4. Filter returns 401 Unauthorized
5. Client must login again to get new token

---

### Q7: Can you explain the JWT filter chain?

**Answer**: 
1. Request arrives at server
2. JwtAuthenticationFilter (our custom filter) runs first
3. Extracts and validates JWT token
4. Sets authentication in SecurityContext
5. Request continues to UsernamePasswordAuthenticationFilter
6. FilterSecurityInterceptor checks authorization
7. Request reaches controller if authorized

---

### Q8: How do you handle JWT token refresh?

**Answer** (for future implementation):
- Issue two tokens: access token (short-lived) and refresh token (long-lived)
- Access token for API requests (expires in 15-30 minutes)
- Refresh token to get new access token (expires in days/weeks)
- Refresh endpoint: `/api/auth/refresh`
- More secure than long-lived access tokens

---

### Q9: What are JWT claims?

**Answer**: Claims are statements about an entity (user) and additional data. Types:
- **Registered**: Standard claims (sub, iat, exp, iss, aud)
- **Public**: Custom claims defined by users
- **Private**: Custom claims for specific use

Example:
```json
{
  "sub": "admin",           // Subject (username)
  "iat": 1716972000,        // Issued at
  "exp": 1716975600,        // Expiration
  "roles": ["ADMIN", "USER"] // Custom claim
}
```

---

### Q10: How do you test JWT authentication?

**Answer**:
1. Test login endpoint with valid/invalid credentials
2. Verify JWT token generation
3. Test protected endpoints with valid token
4. Test with invalid/expired tokens
5. Test role-based access control
6. Test public endpoints without token
7. Use Postman or curl for API testing

---

## Next Steps

### Phase 5 Ideas (Future Learning)

1. **Refresh Token Implementation**
   - Add refresh token mechanism
   - Separate access and refresh tokens
   - Implement token rotation

2. **JWT Token Blacklisting**
   - Implement logout functionality
   - Store revoked tokens in Redis
   - Check blacklist before validation

3. **Role-Based Claims in JWT**
   - Include roles in JWT payload
   - Reduce database queries
   - Faster authorization

4. **OAuth2 Integration**
   - Add Google/GitHub login
   - Implement OAuth2 flow
   - Social authentication

5. **Rate Limiting**
   - Prevent brute force attacks
   - Limit login attempts
   - Use Redis for rate limiting

6. **Audit Logging**
   - Log authentication events
   - Track failed login attempts
   - Security monitoring

7. **Multi-Factor Authentication (MFA)**
   - Add TOTP (Time-based OTP)
   - SMS verification
   - Email verification

8. **API Documentation**
   - Add Swagger/OpenAPI
   - Document all endpoints
   - Interactive API testing

---

## Git Workflow

### Current Branch Status

```bash
# You are on: phase4-jwt-authentication
# Commits ahead of main: 6

git log --oneline
270aa9a Phase 4 Step 5: Created authentication endpoints
9c43d77 Phase 4 Step 4: Updated SecurityConfig for JWT
531e2f9 Phase 4 Step 3: Created JwtAuthenticationFilter
95b5448 Phase 4 Step 2: Created JwtTokenProvider
e2fb8f0 Phase 4 Step 1: Added JWT dependencies
f937681 Added remaining steps guide
```

### Merge to Main

When ready to merge Phase 4 to main:

```bash
# Ensure all changes committed
git status

# Switch to main
git checkout main

# Merge phase4 branch
git merge phase4-jwt-authentication

# Tag the release
git tag -a v2.0-phase4 -m "Phase 4: JWT Authentication Complete"

# Push to remote (if using GitHub)
git push origin main --tags
```

---

## Summary

### What We Accomplished

✅ **Step 1**: Added JWT dependencies (jjwt-api, jjwt-impl, jjwt-jackson)  
✅ **Step 2**: Created JwtTokenProvider for token generation and validation  
✅ **Step 3**: Created JwtAuthenticationFilter for request interception  
✅ **Step 4**: Updated SecurityConfig for stateless JWT authentication  
✅ **Step 5**: Created authentication endpoints (LoginRequest, JwtResponse, AuthController)  
✅ **Step 6**: Tested complete JWT implementation  
✅ **Step 7**: Documented all changes and concepts  

### Files Created/Modified

**New Files** (7):
- `src/main/java/com/security/security/JwtTokenProvider.java`
- `src/main/java/com/security/security/JwtAuthenticationFilter.java`
- `src/main/java/com/security/dto/LoginRequest.java`
- `src/main/java/com/security/dto/JwtResponse.java`
- `src/main/java/com/security/controller/AuthController.java`
- `PHASE4-JWT-STEP5-TESTING-GUIDE.md`
- `PHASE4-JWT-COMPLETE.md`

**Modified Files** (2):
- `pom.xml` (added JWT dependencies)
- `src/main/java/com/security/config/SecurityConfig.java` (JWT configuration)

### Key Learnings

1. ✅ JWT structure and components
2. ✅ Stateless vs stateful authentication
3. ✅ Token generation and validation
4. ✅ Custom Spring Security filters
5. ✅ SecurityContext and authentication
6. ✅ REST API authentication
7. ✅ Role-based access control with JWT
8. ✅ CSRF protection considerations
9. ✅ Token expiration handling
10. ✅ Professional Git workflow

---

## Congratulations! 🎉

You have successfully completed **Phase 4: JWT Authentication**!

You now understand:
- How JWT authentication works
- How to implement JWT in Spring Security
- Difference between stateless and stateful authentication
- How to secure REST APIs
- Professional development practices with Git

**Phase 4 Complete!** Ready for Phase 5 when you are! 🚀

---

## Additional Resources

### Documentation
- [JWT.io](https://jwt.io) - JWT debugger and documentation
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [JJWT Documentation](https://github.com/jwtk/jjwt)

### Tools
- [Postman](https://www.postman.com/) - API testing
- [JWT Decoder](https://jwt.io/#debugger) - Decode and verify JWT tokens

### Best Practices
- Never store JWT secret in code
- Use HTTPS in production
- Keep tokens short-lived
- Implement refresh tokens
- Log authentication events
- Validate all inputs
- Handle errors gracefully

---

**End of Phase 4 Documentation**

*Created: 2026-05-29*  
*Author: Bob (AI Assistant)*  
*Project: Spring Security Learning*
