# JWT Authentication Request Flow - Interview Guide

## 🎯 Purpose

Complete JWT authentication flow explanation for interview preparation. Covers login, token validation, and protected resource access.

---

## JWT Structure

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcxNjk3MjAwMCwiZXhwIjoxNzE2OTc1NjAwfQ.signature
│      HEADER         │                    PAYLOAD                                │ SIGNATURE
```

**Three Parts**:
1. **Header**: `{"alg":"HS256","typ":"JWT"}`
2. **Payload**: `{"sub":"admin","iat":1716972000,"exp":1716975600}`
3. **Signature**: `HMACSHA256(header.payload, secret)`

---

## Scenario 1: User Login (JWT Generation)

### Request
```http
POST /api/auth/login
Content-Type: application/json

{"username":"admin","password":"admin123"}
```

### Flow Diagram
```
Client → AuthController → AuthenticationManager → UserDetailsService
                                                 → PasswordEncoder
                        → JwtTokenProvider → Generate JWT
                        → Return JwtResponse
```

### Step-by-Step

**Step 1: AuthController Receives Request**
```java
@PostMapping("/login")
public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest)
```

**Step 2: Authenticate Credentials**
```java
Authentication authentication = authenticationManager.authenticate(
    new UsernamePasswordAuthenticationToken(
        loginRequest.getUsername(),  // "admin"
        loginRequest.getPassword()   // "admin123"
    )
);
```

**Step 3: AuthenticationManager Process**
- Calls `UserDetailsService.loadUserByUsername("admin")`
- Returns UserDetails with BCrypt password and roles
- Calls `PasswordEncoder.matches("admin123", "$2a$10$...")`
- If match: Returns authenticated Authentication object
- If no match: Throws BadCredentialsException

**Step 4: Generate JWT Token**
```java
String jwt = jwtTokenProvider.generateToken(authentication.getName());

// Inside generateToken():
return Jwts.builder()
        .subject("admin")
        .issuedAt(new Date())
        .expiration(new Date(now + 3600000))  // +1 hour
        .signWith(getSigningKey())
        .compact();
```

**Step 5: Return Response**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin"
}
```

---

## Scenario 2: Accessing Protected Resource

### Request
```http
GET /api/admin/dashboard
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### Flow Diagram
```
Request → JwtAuthenticationFilter → Extract JWT
                                  → Validate Token
                                  → Extract Username
                                  → Load UserDetails
                                  → Create Authentication
                                  → Set in SecurityContext
        → FilterSecurityInterceptor → Check Authorization
        → AdminController → Return Response
```

### Step-by-Step

**Step 1: JwtAuthenticationFilter Intercepts**
```java
protected void doFilterInternal(HttpServletRequest request, ...) {
    String jwt = getJwtFromRequest(request);
    if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
        // Process valid token
    }
    filterChain.doFilter(request, response);
}
```

**Step 2: Extract JWT from Header**
```java
private String getJwtFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");
    // "Bearer eyJhbGciOiJIUzI1NiJ9..."
    if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
        return bearerToken.substring(7);  // Remove "Bearer "
    }
    return null;
}
```

**Step 3: Validate JWT Token**
```java
public boolean validateToken(String token) {
    try {
        Jwts.parser()
            .verifyWith(getSigningKey())  // Verify signature
            .build()
            .parseSignedClaims(token);    // Check expiration
        return true;
    } catch (JwtException e) {
        return false;
    }
}
```

**Validation Checks**:
- ✅ Signature valid (not tampered)
- ✅ Not expired (current time < exp)
- ✅ Format correct (valid JWT structure)

**Step 4: Extract Username**
```java
String username = jwtTokenProvider.getUsernameFromToken(jwt);
// Returns "admin" from token payload
```

**Step 5: Load User Details**
```java
UserDetails userDetails = userDetailsService.loadUserByUsername("admin");
// Returns: username="admin", authorities=[ROLE_ADMIN, ROLE_USER]
```

**Step 6: Create Authentication**
```java
UsernamePasswordAuthenticationToken authentication = 
    new UsernamePasswordAuthenticationToken(
        userDetails,                    // Principal
        null,                          // Credentials (not needed)
        userDetails.getAuthorities()   // [ROLE_ADMIN, ROLE_USER]
    );
```

**Step 7: Set in SecurityContext**
```java
SecurityContextHolder.getContext().setAuthentication(authentication);
```

**Step 8: Authorization Check**
```java
// SecurityConfig
.requestMatchers("/api/admin/**").hasRole("ADMIN")

// FilterSecurityInterceptor checks:
// User has: [ROLE_ADMIN, ROLE_USER]
// Required: ROLE_ADMIN
// Result: ✅ Access granted
```

**Step 9: Controller Executes**
```java
@GetMapping("/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public String getAdminDashboard() {
    return "Admin Dashboard - Welcome admin!";
}
```

**Step 10: Response**
```http
HTTP/1.1 200 OK
Admin Dashboard - Welcome admin! You have ADMIN role access.
```

---

## Scenario 3: Invalid/Expired Token

### Request with Invalid Token
```http
GET /api/admin/dashboard
Authorization: Bearer invalid.jwt.token
```

### Flow

**Steps 1-2**: Same (extract token)

**Step 3: Validation Fails**
```java
public boolean validateToken(String token) {
    try {
        Jwts.parser()...parseSignedClaims(token);  // ❌ Throws JwtException
        return true;
    } catch (JwtException e) {
        return false;  // ❌ Invalid token
    }
}
```

**Step 4: Authentication Not Set**
- Filter continues without setting authentication
- SecurityContext remains empty

**Step 5: Authorization Fails**
- No authentication in SecurityContext
- Required: authenticated user
- Result: 401 Unauthorized

### Response
```http
HTTP/1.1 401 Unauthorized
{"error":"Unauthorized","message":"Full authentication is required"}
```

---

## Scenario 4: Role-Based Access

### User Accessing Admin Endpoint

**Request**:
```http
GET /api/admin/dashboard
Authorization: Bearer USER_JWT_TOKEN
```

**USER_JWT_TOKEN Payload**: `{"sub":"user",...}`

**Flow**:
1. JWT validated ✅
2. Username extracted: "user"
3. User details loaded: authorities=[ROLE_USER]
4. Authentication set in SecurityContext
5. Authorization check:
   - Required: ROLE_ADMIN
   - User has: ROLE_USER
   - Result: ❌ Access Denied

**Response**:
```http
HTTP/1.1 403 Forbidden
{"error":"Access Denied"}
```

### Admin Accessing User Endpoint

**Request**:
```http
GET /api/user/profile
Authorization: Bearer ADMIN_JWT_TOKEN
```

**ADMIN_JWT_TOKEN Payload**: `{"sub":"admin",...}`

**Flow**:
1. JWT validated ✅
2. Username: "admin"
3. User details: authorities=[ROLE_ADMIN, ROLE_USER]
4. Authorization check:
   - Required: ROLE_USER OR ROLE_ADMIN
   - User has: ROLE_ADMIN
   - Result: ✅ Access Granted

**Response**:
```http
HTTP/1.1 200 OK
User Profile - Welcome admin!
```

---

## Component Deep Dive

### 1. JwtTokenProvider

**Purpose**: Generate and validate JWT tokens

**Key Methods**:
```java
// Generate token
public String generateToken(String username) {
    return Jwts.builder()
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(now + 3600000))
            .signWith(getSigningKey())
            .compact();
}

// Validate token
public boolean validateToken(String token) {
    try {
        Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
        return true;
    } catch (JwtException e) {
        return false;
    }
}

// Extract username
public String getUsernameFromToken(String token) {
    return Jwts.parser()...parseSignedClaims(token).getPayload().getSubject();
}
```

### 2. JwtAuthenticationFilter

**Purpose**: Intercept requests and validate JWT

**Key Logic**:
```java
protected void doFilterInternal(...) {
    String jwt = getJwtFromRequest(request);
    if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
        String username = jwtTokenProvider.getUsernameFromToken(jwt);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        Authentication auth = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
    filterChain.doFilter(request, response);
}
```

### 3. SecurityConfig

**Key Configuration**:
```java
http
    .csrf(csrf -> csrf.disable())  // Not needed for JWT
    .sessionManagement(session -> 
        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/auth/**").permitAll()
        .requestMatchers("/api/admin/**").hasRole("ADMIN")
        .anyRequest().authenticated()
    )
    .addFilterBefore(jwtAuthenticationFilter, 
                     UsernamePasswordAuthenticationFilter.class);
```

---

## Interview Questions & Answers

### Q1: Explain JWT authentication flow

**Answer**: 
1. User sends credentials to login endpoint
2. Server validates credentials using AuthenticationManager
3. If valid, generates JWT token with username, issue time, expiration
4. Token signed with secret key using HS256
5. Client stores token and includes in Authorization header for subsequent requests
6. JwtAuthenticationFilter validates token on each request
7. If valid, sets authentication in SecurityContext
8. Spring Security checks authorization based on roles

### Q2: What are the three parts of JWT?

**Answer**:
1. **Header**: Algorithm and type `{"alg":"HS256","typ":"JWT"}`
2. **Payload**: Claims/data `{"sub":"admin","iat":...,"exp":...}`
3. **Signature**: Verification `HMACSHA256(header.payload, secret)`

### Q3: How does JWT validation work?

**Answer**:
1. **Signature Verification**: Recalculate signature and compare
2. **Expiration Check**: Compare current time with exp claim
3. **Format Validation**: Check structure and encoding

```java
Jwts.parser()
    .verifyWith(getSigningKey())  // Signature check
    .build()
    .parseSignedClaims(token);    // Expiration & format check
```

### Q4: Why disable CSRF for JWT?

**Answer**:
- CSRF attacks exploit cookies sent automatically by browsers
- JWT stored in localStorage/memory, not cookies
- JWT sent in Authorization header (not automatic)
- Attacker can't access JWT from different origin
- Same-origin policy protects localStorage
- CSRF only needed for cookie-based authentication

### Q5: Stateless vs Stateful authentication?

**Answer**:

| Aspect | Stateless (JWT) | Stateful (Session) |
|--------|----------------|-------------------|
| Storage | Client stores token | Server stores session |
| Scalability | Easy (no server state) | Hard (session replication) |
| Memory | Low | High |
| Validation | Verify signature | Lookup in DB |
| Logout | Client discards token | Server destroys session |
| Cross-domain | Easy | Difficult |

### Q6: How to handle JWT expiration?

**Answer**:

**Current**: Token expires after 1 hour, user must login again

**Production**: Use refresh tokens
- Access token: Short-lived (15-30 min)
- Refresh token: Long-lived (7-30 days)
- When access token expires, use refresh token to get new one
- When refresh token expires, user must login

```java
@PostMapping("/refresh")
public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
    if (jwtTokenProvider.validateToken(request.getRefreshToken())) {
        String username = jwtTokenProvider.getUsernameFromToken(request.getRefreshToken());
        String newAccessToken = jwtTokenProvider.generateAccessToken(username);
        return ResponseEntity.ok(new JwtResponse(newAccessToken));
    }
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
}
```

### Q7: Where to store JWT on client?

**Answer**:

**Options**:
1. **localStorage**: Persists across sessions, vulnerable to XSS
2. **sessionStorage**: Cleared on tab close, still vulnerable to XSS
3. **Memory (React state)**: Most secure, lost on refresh
4. **HttpOnly Cookie**: Protected from XSS, vulnerable to CSRF

**Best Practice**: Memory + refresh token in HttpOnly cookie

### Q8: How to implement logout with JWT?

**Answer**:

**Client-Side** (Simple):
```javascript
localStorage.removeItem('jwt_token');
window.location.href = '/login';
```

**Server-Side** (Token Blacklist):
```java
@Service
public class TokenBlacklistService {
    private Set<String> blacklistedTokens = new HashSet<>();
    
    public void blacklistToken(String token) {
        blacklistedTokens.add(token);
    }
    
    public boolean isBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
}

// In filter
if (!tokenBlacklistService.isBlacklisted(jwt) && validateToken(jwt)) {
    // Process token
}
```

### Q9: JWT vs Session-based authentication?

**Answer**:

**JWT Advantages**:
- ✅ Stateless (no server storage)
- ✅ Scalable (no session replication)
- ✅ Cross-domain support
- ✅ Mobile-friendly
- ✅ Microservices-friendly

**Session Advantages**:
- ✅ Easy logout (destroy session)
- ✅ Easy revocation
- ✅ Smaller payload (just session ID)
- ✅ Server controls everything

**Use JWT when**: REST APIs, microservices, mobile apps, SPAs
**Use Sessions when**: Traditional web apps, need immediate revocation

### Q10: Security best practices for JWT?

**Answer**:
1. ✅ Use strong secret key (256+ bits)
2. ✅ Store secret in environment variables
3. ✅ Use HTTPS in production
4. ✅ Short token expiration (15-30 min)
5. ✅ Implement refresh tokens
6. ✅ Validate all inputs
7. ✅ Log authentication events
8. ✅ Implement rate limiting
9. ✅ Use BCrypt for passwords
10. ✅ Never store sensitive data in JWT payload

---

## Comparison: JWT vs Form-Based

| Feature | JWT (Phase 4) | Form-Based (Phase 3) |
|---------|--------------|---------------------|
| Authentication | REST API endpoint | Form login page |
| Token/Session | JWT in header | Session ID in cookie |
| Storage | Client (localStorage) | Server (memory/DB) |
| Stateless | Yes | No |
| CSRF Protection | Disabled | Enabled |
| Scalability | High | Moderate |
| Mobile Support | Excellent | Limited |
| Logout | Client discards token | Server destroys session |
| Expiration | Token expiration | Server controls |
| Use Case | REST APIs, SPAs, Mobile | Traditional web apps |

---

## Summary

### Key Points for Interviews

1. **JWT Structure**: Header.Payload.Signature
2. **Stateless**: No server-side session storage
3. **Validation**: Signature verification + expiration check
4. **Filter Chain**: JwtAuthenticationFilter → FilterSecurityInterceptor → Controller
5. **SecurityContext**: Thread-local storage for authentication
6. **CSRF**: Disabled for JWT (not needed)
7. **Roles**: Stored in UserDetails, checked by Spring Security
8. **Expiration**: Configurable, typically 15-60 minutes
9. **Refresh Tokens**: For production, implement token refresh
10. **Security**: HTTPS, strong secrets, short expiration, rate limiting

### Common Interview Scenarios

✅ Explain complete login flow  
✅ Explain protected resource access  
✅ Handle invalid/expired tokens  
✅ Implement role-based access  
✅ Compare JWT vs sessions  
✅ Discuss security considerations  
✅ Explain token storage options  
✅ Implement logout functionality  

---

**Last Updated**: 2026-05-29  
**Phase**: 4 - JWT Authentication  
**Status**: ✅ Complete Interview Guide