# Phase 4 - Step 3: JWT Authentication Filter 🔍

## 🎯 What We're Doing in This Step

Creating a **JwtAuthenticationFilter** that intercepts every HTTP request to:
1. Extract JWT token from Authorization header
2. Validate the token
3. Extract username from token
4. Load user details
5. Set authentication in SecurityContext

---

## 📚 Understanding Authentication Filter

### What is a Filter?

Think of it as a **Security Checkpoint**:
- Every request passes through it
- Checks if user has valid JWT token
- Allows or denies access
- Runs before reaching your controllers

### Real-World Analogy:

```
Filter = Airport Security Checkpoint

Request arrives → Check passport (JWT token)
├── No passport? → Deny entry
├── Invalid passport? → Deny entry
├── Expired passport? → Deny entry
└── Valid passport? → Allow entry + Record identity

Then passenger (request) proceeds to gate (controller)
```

---

## 🔄 Request Flow with JWT Filter

### Complete Flow:

```
1. Client sends request
   GET /api/user/profile
   Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
   ↓
2. JwtAuthenticationFilter intercepts
   ↓
3. Extract token from header
   token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
   ↓
4. Validate token
   jwtTokenProvider.validateToken(token) → true
   ↓
5. Extract username
   username = jwtTokenProvider.getUsernameFromToken(token) → "user"
   ↓
6. Load user details
   UserDetails userDetails = userDetailsService.loadUserByUsername("user")
   ↓
7. Create authentication
   Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities)
   ↓
8. Set in SecurityContext
   SecurityContextHolder.getContext().setAuthentication(auth)
   ↓
9. Continue to controller
   User is now authenticated!
   ↓
10. Controller executes
    return "User Profile Data"
```

---

## 🔍 Filter Components

### 1. **doFilterInternal() Method**

The main method that processes each request:

```java
@Override
protected void doFilterInternal(
    HttpServletRequest request,
    HttpServletResponse response,
    FilterChain filterChain
) throws ServletException, IOException {
    // 1. Extract JWT token
    // 2. Validate token
    // 3. Set authentication
    // 4. Continue filter chain
}
```

### 2. **Token Extraction**

```java
private String getJwtFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");
    
    // Check if header exists and starts with "Bearer "
    if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
        return bearerToken.substring(7); // Remove "Bearer " prefix
    }
    
    return null;
}
```

**Example:**
```
Input: "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
Output: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 3. **Authentication Creation**

```java
UsernamePasswordAuthenticationToken authentication = 
    new UsernamePasswordAuthenticationToken(
        userDetails,           // Principal (user)
        null,                  // Credentials (not needed for JWT)
        userDetails.getAuthorities()  // Roles/permissions
    );

authentication.setDetails(
    new WebAuthenticationDetailsImpl(request)  // Request details
);
```

---

## 🎓 Understanding Key Concepts

### 1. **OncePerRequestFilter**

```java
public class JwtAuthenticationFilter extends OncePerRequestFilter
```

**Why extend OncePerRequestFilter?**
- ✅ Guarantees filter runs once per request
- ✅ Prevents duplicate processing
- ✅ Spring Security best practice

**Alternative:**
```java
// ❌ Don't use this
public class JwtAuthenticationFilter implements Filter
// Can run multiple times per request
```

### 2. **SecurityContextHolder**

```java
SecurityContextHolder.getContext().setAuthentication(authentication);
```

**What is SecurityContextHolder?**
- Thread-local storage for authentication
- Accessible throughout the request
- Cleared after request completes

**How it works:**
```java
// Filter sets authentication
SecurityContextHolder.getContext().setAuthentication(auth);

// Controller can access it
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String username = auth.getName();
```

### 3. **FilterChain**

```java
filterChain.doFilter(request, response);
```

**What is FilterChain?**
- Chain of filters processing the request
- Each filter calls the next one
- Request passes through all filters

**Filter Order:**
```
Request
  ↓
[JwtAuthenticationFilter] ← Our filter
  ↓
[Other Security Filters]
  ↓
[Controller]
  ↓
Response
```

---

## 📊 Comparison: Form-Based vs JWT Filter

### Form-Based (Phase 3):
```java
// UsernamePasswordAuthenticationFilter
1. User submits login form
2. Filter extracts username/password
3. Authenticates with AuthenticationManager
4. Creates session
5. Stores in SecurityContext
6. Sets JSESSIONID cookie

// Subsequent requests
1. SecurityContextPersistenceFilter
2. Loads authentication from session
3. Sets in SecurityContext
```

### JWT (Phase 4):
```java
// JwtAuthenticationFilter
1. Extract JWT from Authorization header
2. Validate token signature
3. Extract username from token
4. Load user details
5. Create authentication
6. Set in SecurityContext
7. No session needed!

// Every request
Same process - stateless!
```

---

## 🔒 Security Considerations

### 1. **Token Validation**

```java
// ✅ GOOD - Always validate
if (jwtTokenProvider.validateToken(jwt)) {
    // Process token
}

// ❌ BAD - Never skip validation
String username = jwtTokenProvider.getUsernameFromToken(jwt);
// What if token is expired or tampered?
```

### 2. **Error Handling**

```java
try {
    // Process JWT
} catch (Exception e) {
    // ✅ GOOD - Log and continue
    logger.error("Cannot set user authentication: {}", e);
    // Don't set authentication
    // Request will be unauthorized
}

// ❌ BAD - Throw exception
// Breaks the filter chain
```

### 3. **Null Checks**

```java
// ✅ GOOD - Check for null
String jwt = getJwtFromRequest(request);
if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
    // Process
}

// ❌ BAD - No null check
String username = jwtTokenProvider.getUsernameFromToken(jwt);
// NullPointerException if jwt is null
```

---

## 🎯 What Happens in Different Scenarios

### Scenario 1: Valid JWT Token

```
Request: GET /api/user/profile
Header: Authorization: Bearer <valid-token>

Filter Process:
1. Extract token ✅
2. Validate token ✅
3. Extract username ✅
4. Load user details ✅
5. Set authentication ✅
6. Continue to controller ✅

Result: Request succeeds, user authenticated
```

### Scenario 2: No JWT Token

```
Request: GET /api/user/profile
Header: (no Authorization header)

Filter Process:
1. Extract token → null
2. Skip authentication
3. Continue to controller

Result: Request reaches controller but user not authenticated
Controller/SecurityConfig will deny access (401 Unauthorized)
```

### Scenario 3: Invalid/Expired JWT Token

```
Request: GET /api/user/profile
Header: Authorization: Bearer <expired-token>

Filter Process:
1. Extract token ✅
2. Validate token ❌ (expired)
3. Skip authentication
4. Continue to controller

Result: User not authenticated, access denied (401 Unauthorized)
```

### Scenario 4: Malformed Token

```
Request: GET /api/user/profile
Header: Authorization: Bearer invalid-token-format

Filter Process:
1. Extract token ✅
2. Validate token ❌ (malformed)
3. Log error
4. Skip authentication
5. Continue to controller

Result: User not authenticated, access denied
```

---

## 💡 Key Takeaways

### 1. **Filter Runs on Every Request**
- Intercepts all HTTP requests
- Checks for JWT token
- Sets authentication if valid

### 2. **Stateless Authentication**
- No session storage
- Token contains all information
- Each request is independent

### 3. **SecurityContext is Key**
- Stores authentication for current request
- Accessible throughout application
- Cleared after request completes

### 4. **Error Handling is Important**
- Always validate tokens
- Handle exceptions gracefully
- Log errors for debugging

---

## 🚀 After This Step

You'll have:
- ✅ Filter that intercepts requests
- ✅ Token extraction from headers
- ✅ Token validation
- ✅ Authentication setup

Next steps:
- Update SecurityConfig to use JWT filter
- Create login endpoint
- Test the complete flow

---

**Ready to create the JwtAuthenticationFilter!** 🔍