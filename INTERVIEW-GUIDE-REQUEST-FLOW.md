# Spring Security Request Flow - Interview Guide 🎤

## 📋 Table of Contents
1. [Complete Request Flow Overview](#complete-request-flow-overview)
2. [Scenario 1: First-Time Login](#scenario-1-first-time-login)
3. [Scenario 2: Accessing Protected Resource](#scenario-2-accessing-protected-resource)
4. [Scenario 3: Role-Based Access](#scenario-3-role-based-access)
5. [Scenario 4: Access Denied](#scenario-4-access-denied)
6. [Interview Questions & Answers](#interview-questions--answers)
7. [Key Points to Remember](#key-points-to-remember)

---

## Complete Request Flow Overview

### 🎯 The Big Picture

```
┌─────────────┐
│   Browser   │
│   (Client)  │
└──────┬──────┘
       │ HTTP Request
       ↓
┌─────────────────────────────────────────────────────────┐
│              Spring Security Filter Chain                │
│  ┌────────────────────────────────────────────────┐    │
│  │  1. SecurityContextPersistenceFilter           │    │
│  │     ↓ (Load existing authentication)           │    │
│  │  2. UsernamePasswordAuthenticationFilter       │    │
│  │     ↓ (Process login)                          │    │
│  │  3. ExceptionTranslationFilter                 │    │
│  │     ↓ (Handle security exceptions)             │    │
│  │  4. FilterSecurityInterceptor                  │    │
│  │     ↓ (Check authorization)                    │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────────────────────┐
│           Authentication Manager                         │
│  ┌────────────────────────────────────────────────┐    │
│  │  AuthenticationProvider                        │    │
│  │     ↓                                          │    │
│  │  UserDetailsService.loadUserByUsername()      │    │
│  │     ↓                                          │    │
│  │  PasswordEncoder.matches()                    │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
       │
       ↓
┌─────────────────────────────────────────────────────────┐
│              Your Controller                             │
│  @GetMapping("/api/user/profile")                       │
│  @PreAuthorize("hasRole('USER')")                       │
└─────────────────────────────────────────────────────────┘
       │
       ↓
┌─────────────┐
│   Response  │
│  to Client  │
└─────────────┘
```

---

## Scenario 1: First-Time Login

### 📝 User Story
**User:** John wants to login with username "user" and password "user123"

### 🔄 Complete Flow (Step-by-Step)

#### **Step 1: User Submits Login Form**
```
POST /login
Content-Type: application/x-www-form-urlencoded

username=user&password=user123
```

**What happens:**
- Browser sends POST request to `/login` endpoint
- Request contains username and password

---

#### **Step 2: Request Enters Filter Chain**
```java
// SecurityContextPersistenceFilter (First Filter)
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    // Check if SecurityContext exists in session
    SecurityContext context = SecurityContextHolder.getContext();
    
    if (context.getAuthentication() == null) {
        // No existing authentication - this is a new login
        System.out.println("No existing authentication found");
    }
    
    chain.doFilter(req, res); // Pass to next filter
}
```

**Interview Answer:**
> "The request first enters the SecurityContextPersistenceFilter. This filter checks if there's an existing SecurityContext in the HTTP session. For a first-time login, there won't be any, so it creates an empty SecurityContext and passes the request to the next filter."

---

#### **Step 3: UsernamePasswordAuthenticationFilter**
```java
// UsernamePasswordAuthenticationFilter
public Authentication attemptAuthentication(HttpServletRequest request) {
    // 1. Extract username and password from request
    String username = request.getParameter("username"); // "user"
    String password = request.getParameter("password"); // "user123"
    
    System.out.println("Attempting authentication for user: " + username);
    
    // 2. Create an unauthenticated Authentication object
    UsernamePasswordAuthenticationToken authRequest = 
        new UsernamePasswordAuthenticationToken(username, password);
    
    // 3. Delegate to AuthenticationManager
    return this.getAuthenticationManager().authenticate(authRequest);
}
```

**Interview Answer:**
> "The UsernamePasswordAuthenticationFilter intercepts the login request. It extracts the username and password from the request parameters, creates an unauthenticated UsernamePasswordAuthenticationToken, and passes it to the AuthenticationManager for verification."

---

#### **Step 4: AuthenticationManager Delegates to Provider**
```java
// ProviderManager (AuthenticationManager implementation)
public Authentication authenticate(Authentication authentication) {
    String username = authentication.getName(); // "user"
    
    System.out.println("AuthenticationManager received authentication request");
    
    // Iterate through AuthenticationProviders
    for (AuthenticationProvider provider : providers) {
        if (provider.supports(authentication.getClass())) {
            // Found a provider that can handle this authentication
            return provider.authenticate(authentication);
        }
    }
    
    throw new ProviderNotFoundException("No provider found");
}
```

**Interview Answer:**
> "The AuthenticationManager (typically ProviderManager) receives the authentication request and delegates it to an appropriate AuthenticationProvider. In our case, it uses DaoAuthenticationProvider which handles username/password authentication."

---

#### **Step 5: DaoAuthenticationProvider Loads User**
```java
// DaoAuthenticationProvider
public Authentication authenticate(Authentication authentication) {
    String username = authentication.getName(); // "user"
    
    // 1. Load user details from UserDetailsService
    UserDetails user = this.userDetailsService.loadUserByUsername(username);
    
    System.out.println("Loaded user: " + user.getUsername());
    System.out.println("User roles: " + user.getAuthorities());
    
    // 2. Check if user account is valid
    if (!user.isAccountNonLocked()) {
        throw new LockedException("Account is locked");
    }
    
    if (!user.isEnabled()) {
        throw new DisabledException("Account is disabled");
    }
    
    // 3. Verify password
    String presentedPassword = authentication.getCredentials().toString();
    if (!passwordEncoder.matches(presentedPassword, user.getPassword())) {
        throw new BadCredentialsException("Invalid password");
    }
    
    // 4. Create authenticated token
    UsernamePasswordAuthenticationToken result = 
        new UsernamePasswordAuthenticationToken(
            user, 
            user.getPassword(), 
            user.getAuthorities()
        );
    
    return result;
}
```

**Interview Answer:**
> "The DaoAuthenticationProvider calls UserDetailsService.loadUserByUsername() to retrieve user information from storage. In our case, it loads from InMemoryUserDetailsManager. It then verifies the password using PasswordEncoder.matches() which compares the provided password with the stored BCrypt hash. If everything is valid, it creates an authenticated UsernamePasswordAuthenticationToken with the user's authorities."

---

#### **Step 6: UserDetailsService Loads User**
```java
// InMemoryUserDetailsManager (Our implementation)
public UserDetails loadUserByUsername(String username) {
    System.out.println("Loading user from memory: " + username);
    
    // Search for user in memory
    UserDetails user = users.get(username.toLowerCase());
    
    if (user == null) {
        throw new UsernameNotFoundException("User not found: " + username);
    }
    
    // Return user with encoded password and roles
    return user;
    /*
     * Returns:
     * username: "user"
     * password: "$2a$10$..." (BCrypt hash)
     * authorities: [ROLE_USER]
     */
}
```

**Interview Answer:**
> "The UserDetailsService is responsible for loading user-specific data. In our implementation, we use InMemoryUserDetailsManager which stores users in memory. It searches for the user by username and returns a UserDetails object containing the username, encoded password, and granted authorities (roles)."

---

#### **Step 7: Password Verification**
```java
// BCryptPasswordEncoder
public boolean matches(CharSequence rawPassword, String encodedPassword) {
    // rawPassword: "user123" (what user typed)
    // encodedPassword: "$2a$10$..." (stored BCrypt hash)
    
    System.out.println("Verifying password...");
    
    // BCrypt hashes the raw password with the same salt
    // and compares with stored hash
    boolean matches = BCrypt.checkpw(rawPassword.toString(), encodedPassword);
    
    System.out.println("Password match: " + matches);
    
    return matches;
}
```

**Interview Answer:**
> "The PasswordEncoder (BCryptPasswordEncoder in our case) verifies the password. It takes the raw password entered by the user and the stored BCrypt hash. BCrypt extracts the salt from the stored hash, hashes the raw password with the same salt, and compares the results. This is a one-way operation - we never decrypt the stored password."

---

#### **Step 8: Authentication Success**
```java
// UsernamePasswordAuthenticationFilter (Success Handler)
protected void successfulAuthentication(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain,
        Authentication authResult) {
    
    System.out.println("Authentication successful for: " + authResult.getName());
    
    // 1. Store authentication in SecurityContext
    SecurityContextHolder.getContext().setAuthentication(authResult);
    
    // 2. Create HTTP session and store SecurityContext
    HttpSession session = request.getSession(true);
    session.setAttribute("SPRING_SECURITY_CONTEXT", 
                        SecurityContextHolder.getContext());
    
    // 3. Set JSESSIONID cookie
    // Cookie: JSESSIONID=ABC123...
    
    // 4. Redirect to success URL
    response.sendRedirect("/dashboard");
}
```

**Interview Answer:**
> "Upon successful authentication, the filter stores the Authentication object in the SecurityContext. It then creates an HTTP session, stores the SecurityContext in the session, and sets a JSESSIONID cookie in the response. This cookie will be used for subsequent requests to maintain the session. Finally, it redirects the user to the configured success URL."

---

### 📊 Summary of Login Flow

```
User submits credentials
    ↓
SecurityContextPersistenceFilter (checks for existing session)
    ↓
UsernamePasswordAuthenticationFilter (extracts credentials)
    ↓
AuthenticationManager (coordinates authentication)
    ↓
DaoAuthenticationProvider (handles username/password auth)
    ↓
UserDetailsService (loads user from storage)
    ↓
PasswordEncoder (verifies password)
    ↓
Authentication object created (with authorities)
    ↓
SecurityContext updated
    ↓
Session created with JSESSIONID cookie
    ↓
User redirected to success page
```

---

## Scenario 2: Accessing Protected Resource

### 📝 User Story
**User:** John (already logged in) wants to access `/api/user/profile`

### 🔄 Complete Flow

#### **Step 1: Browser Sends Request with Session Cookie**
```
GET /api/user/profile
Cookie: JSESSIONID=ABC123...
```

**What happens:**
- Browser automatically includes JSESSIONID cookie
- This cookie identifies the user's session

---

#### **Step 2: SecurityContextPersistenceFilter Loads Session**
```java
// SecurityContextPersistenceFilter
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    HttpServletRequest request = (HttpServletRequest) req;
    
    // 1. Get session from request
    HttpSession session = request.getSession(false);
    
    if (session != null) {
        // 2. Load SecurityContext from session
        SecurityContext context = 
            (SecurityContext) session.getAttribute("SPRING_SECURITY_CONTEXT");
        
        if (context != null) {
            // 3. Set it in SecurityContextHolder
            SecurityContextHolder.setContext(context);
            
            Authentication auth = context.getAuthentication();
            System.out.println("Loaded authentication for: " + auth.getName());
            System.out.println("User authorities: " + auth.getAuthorities());
        }
    }
    
    chain.doFilter(req, res);
}
```

**Interview Answer:**
> "For subsequent requests, the SecurityContextPersistenceFilter retrieves the HTTP session using the JSESSIONID cookie. It loads the SecurityContext from the session and sets it in the SecurityContextHolder. This makes the authentication information available throughout the request processing. The user doesn't need to login again."

---

#### **Step 3: FilterSecurityInterceptor Checks Authorization**
```java
// FilterSecurityInterceptor
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    HttpServletRequest request = (HttpServletRequest) req;
    
    // 1. Get current authentication
    Authentication authentication = 
        SecurityContextHolder.getContext().getAuthentication();
    
    System.out.println("Checking authorization for: " + request.getRequestURI());
    System.out.println("User: " + authentication.getName());
    System.out.println("Authorities: " + authentication.getAuthorities());
    
    // 2. Get security metadata for this URL
    // From SecurityFilterChain configuration:
    // .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
    
    Collection<ConfigAttribute> attributes = 
        obtainSecurityMetadataSource().getAttributes(request);
    
    // 3. Check if user has required authorities
    try {
        accessDecisionManager.decide(authentication, request, attributes);
        System.out.println("Access granted");
    } catch (AccessDeniedException e) {
        System.out.println("Access denied");
        throw e;
    }
    
    // 4. If authorized, continue to controller
    chain.doFilter(req, res);
}
```

**Interview Answer:**
> "The FilterSecurityInterceptor is responsible for authorization. It retrieves the current Authentication from SecurityContextHolder and checks if the user has the required authorities to access the requested URL. It compares the user's roles (from Authentication) with the required roles (from SecurityFilterChain configuration). If authorized, the request proceeds to the controller; otherwise, it throws AccessDeniedException."

---

#### **Step 4: Method Security Check (Optional)**
```java
// If controller has @PreAuthorize annotation
@GetMapping("/api/user/profile")
@PreAuthorize("hasRole('USER')")
public String userProfile() {
    // Before this method executes, Spring Security checks:
    
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    
    // 1. Evaluate @PreAuthorize expression
    boolean hasRole = auth.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));
    
    System.out.println("Method security check - hasRole('USER'): " + hasRole);
    
    if (!hasRole) {
        throw new AccessDeniedException("Insufficient permissions");
    }
    
    // 2. If check passes, execute method
    return "User Profile Data";
}
```

**Interview Answer:**
> "If the controller method has @PreAuthorize annotation, Spring Security performs an additional authorization check before executing the method. It evaluates the SpEL expression in the annotation against the current Authentication. This provides method-level security in addition to URL-level security. Only if both checks pass will the method execute."

---

#### **Step 5: Controller Execution**
```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public String userProfile() {
        // Get current user information
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        System.out.println("Executing controller method for user: " + username);
        
        // Business logic here
        return "Profile for user: " + username;
    }
}
```

**Interview Answer:**
> "Once all security checks pass, the controller method executes. The method can access the current user's information through SecurityContextHolder. After processing, it returns the response which goes back through the filter chain to the client."

---

### 📊 Summary of Protected Resource Access

```
Request with JSESSIONID cookie
    ↓
SecurityContextPersistenceFilter (loads authentication from session)
    ↓
FilterSecurityInterceptor (checks URL-level authorization)
    ↓
Method Security Interceptor (checks @PreAuthorize if present)
    ↓
Controller method executes
    ↓
Response sent back to client
```

---

## Scenario 3: Role-Based Access

### 📝 User Story
**User:** John (USER role) tries to access admin endpoint `/api/admin/dashboard`

### 🔄 Complete Flow

#### **Step 1-2: Same as Scenario 2**
- Request includes JSESSIONID
- SecurityContext loaded from session

#### **Step 3: Authorization Check Fails**
```java
// FilterSecurityInterceptor
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    
    System.out.println("Checking access to: /api/admin/dashboard");
    System.out.println("User: " + auth.getName());
    System.out.println("User roles: " + auth.getAuthorities()); // [ROLE_USER]
    System.out.println("Required role: ROLE_ADMIN");
    
    // Check if user has ROLE_ADMIN
    boolean hasAdminRole = auth.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    
    if (!hasAdminRole) {
        System.out.println("Access denied - insufficient privileges");
        throw new AccessDeniedException("Access is denied");
    }
}
```

**Interview Answer:**
> "When a user with USER role tries to access an admin endpoint, the FilterSecurityInterceptor checks the user's authorities against the required role. Since the user only has ROLE_USER but the endpoint requires ROLE_ADMIN, the check fails and AccessDeniedException is thrown."

---

#### **Step 4: ExceptionTranslationFilter Handles Exception**
```java
// ExceptionTranslationFilter
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    try {
        chain.doFilter(req, res);
    } catch (AccessDeniedException e) {
        System.out.println("Caught AccessDeniedException");
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            // User not authenticated - redirect to login
            System.out.println("User not authenticated - redirecting to login");
            sendStartAuthentication(req, res);
        } else {
            // User authenticated but not authorized - send 403
            System.out.println("User authenticated but not authorized - sending 403");
            accessDeniedHandler.handle(req, res, e);
            // Response: HTTP 403 Forbidden
        }
    }
}
```

**Interview Answer:**
> "The ExceptionTranslationFilter catches the AccessDeniedException. It checks if the user is authenticated. If not authenticated, it redirects to the login page. If authenticated but not authorized (like in this case), it sends an HTTP 403 Forbidden response to the client."

---

### 📊 Summary of Access Denied Flow

```
Request with JSESSIONID
    ↓
SecurityContext loaded (user has ROLE_USER)
    ↓
FilterSecurityInterceptor checks authorization
    ↓
User has ROLE_USER, endpoint requires ROLE_ADMIN
    ↓
AccessDeniedException thrown
    ↓
ExceptionTranslationFilter catches exception
    ↓
User is authenticated → Send 403 Forbidden
    ↓
Client receives 403 response
```

---

## Scenario 4: Access Denied

### 📝 User Story
**User:** Anonymous user (not logged in) tries to access `/api/user/profile`

### 🔄 Complete Flow

#### **Step 1: Request Without Session**
```
GET /api/user/profile
(No JSESSIONID cookie)
```

#### **Step 2: SecurityContextPersistenceFilter**
```java
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    HttpSession session = request.getSession(false);
    
    if (session == null) {
        System.out.println("No session found - user not authenticated");
        // Create empty SecurityContext
        SecurityContextHolder.createEmptyContext();
    }
    
    chain.doFilter(req, res);
}
```

#### **Step 3: Authorization Check Fails**
```java
// FilterSecurityInterceptor
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    
    if (auth == null || !auth.isAuthenticated()) {
        System.out.println("User not authenticated");
        throw new AuthenticationCredentialsNotFoundException("No authentication");
    }
}
```

#### **Step 4: Redirect to Login**
```java
// ExceptionTranslationFilter
catch (AuthenticationException | AccessDeniedException e) {
    if (auth == null || auth instanceof AnonymousAuthenticationToken) {
        System.out.println("Redirecting to login page");
        
        // Save original request
        requestCache.saveRequest(request, response);
        
        // Redirect to login
        response.sendRedirect("/login");
    }
}
```

**Interview Answer:**
> "When an unauthenticated user tries to access a protected resource, the SecurityContextPersistenceFilter finds no session. The FilterSecurityInterceptor detects no authentication and throws an exception. The ExceptionTranslationFilter catches this, saves the original request URL, and redirects the user to the login page. After successful login, the user will be redirected back to the originally requested URL."

---

## Interview Questions & Answers

### Q1: "Explain the Spring Security filter chain"

**Answer:**
> "Spring Security uses a chain of filters to process every HTTP request. The key filters are:
> 
> 1. **SecurityContextPersistenceFilter** - Loads/saves SecurityContext from/to HTTP session
> 2. **UsernamePasswordAuthenticationFilter** - Processes login requests
> 3. **ExceptionTranslationFilter** - Handles security exceptions
> 4. **FilterSecurityInterceptor** - Performs authorization checks
> 
> Each filter has a specific responsibility and they work together to provide comprehensive security. The request passes through each filter in order, and each filter can either allow the request to continue or stop it by throwing an exception."

---

### Q2: "How does Spring Security remember a logged-in user?"

**Answer:**
> "Spring Security uses HTTP sessions and cookies:
> 
> 1. After successful authentication, it creates an Authentication object
> 2. This object is stored in a SecurityContext
> 3. The SecurityContext is saved in the HTTP session
> 4. A JSESSIONID cookie is sent to the browser
> 5. For subsequent requests, the browser sends this cookie
> 6. SecurityContextPersistenceFilter uses the cookie to retrieve the session
> 7. It loads the SecurityContext from the session
> 8. The user's authentication is available throughout the request
> 
> This is called session-based authentication. The session typically expires after 30 minutes of inactivity."

---

### Q3: "What's the difference between authentication and authorization?"

**Answer:**
> "Authentication and authorization are two distinct steps:
> 
> **Authentication** (Who are you?):
> - Verifies user identity
> - Happens during login
> - Handled by AuthenticationManager and UserDetailsService
> - Checks username and password
> - Creates Authentication object
> 
> **Authorization** (What can you do?):
> - Determines access rights
> - Happens on every request
> - Handled by FilterSecurityInterceptor
> - Checks user's roles/authorities
> - Allows or denies access to resources
> 
> Example: John authenticates with username/password (authentication), then tries to access admin page - system checks if he has ADMIN role (authorization)."

---

### Q4: "How does password verification work?"

**Answer:**
> "Password verification uses one-way hashing with BCrypt:
> 
> **During user creation:**
> 1. Plain password: 'user123'
> 2. BCrypt generates random salt
> 3. Hashes password with salt: '$2a$10$...'
> 4. Stores hash in database (never stores plain password)
> 
> **During login:**
> 1. User enters password: 'user123'
> 2. System retrieves stored hash: '$2a$10$...'
> 3. BCrypt extracts salt from stored hash
> 4. Hashes entered password with same salt
> 5. Compares new hash with stored hash
> 6. If they match, password is correct
> 
> This is secure because:
> - Original password cannot be recovered from hash
> - Each password has unique salt (prevents rainbow table attacks)
> - BCrypt is computationally expensive (slows brute force attacks)"

---

### Q5: "Explain @PreAuthorize annotation"

**Answer:**
> "@PreAuthorize provides method-level security:
> 
> ```java
> @PreAuthorize('hasRole(\"ADMIN\")')
> public void deleteUser(Long id) { }
> ```
> 
> **How it works:**
> 1. Requires @EnableMethodSecurity in configuration
> 2. Spring creates a proxy around the method
> 3. Before method execution, proxy evaluates the expression
> 4. Gets current Authentication from SecurityContextHolder
> 5. Checks if user has required role
> 6. If yes, method executes; if no, throws AccessDeniedException
> 
> **Benefits:**
> - Fine-grained security at method level
> - Can use SpEL expressions for complex logic
> - Works with method parameters
> - Complements URL-based security
> 
> **Example expressions:**
> - `hasRole('ADMIN')` - Single role
> - `hasAnyRole('USER', 'ADMIN')` - Multiple roles
> - `#userId == authentication.principal.id` - Parameter check"

---

### Q6: "What happens when access is denied?"

**Answer:**
> "When access is denied, Spring Security follows this flow:
> 
> 1. **FilterSecurityInterceptor** detects insufficient permissions
> 2. Throws **AccessDeniedException**
> 3. **ExceptionTranslationFilter** catches the exception
> 4. Checks if user is authenticated:
> 
> **If NOT authenticated:**
> - Saves original request URL
> - Redirects to login page
> - After login, redirects back to original URL
> 
> **If authenticated but not authorized:**
> - Sends HTTP 403 Forbidden response
> - User sees 'Access Denied' page
> - No redirect (user is already logged in)
> 
> This distinction is important: unauthenticated users get login page, authenticated users get 403 error."

---

### Q7: "How do you secure REST APIs?"

**Answer:**
> "For REST APIs, we typically use stateless authentication:
> 
> **Session-based (what we implemented):**
> - Good for traditional web apps
> - Uses cookies and sessions
> - Server maintains session state
> 
> **Token-based (for REST APIs):**
> - Use JWT (JSON Web Tokens)
> - Client sends token in Authorization header
> - Server validates token without session
> - Stateless - better for microservices
> 
> **Configuration differences:**
> ```java
> // Session-based
> .sessionManagement(session -> session
>     .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
> 
> // Stateless (JWT)
> .sessionManagement(session -> session
>     .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
> ```
> 
> For REST APIs, we'd also disable CSRF protection and use JWT tokens instead of sessions."

---

## Key Points to Remember

### 🎯 For Interviews

1. **Filter Chain Order Matters**
   - SecurityContextPersistenceFilter comes first
   - UsernamePasswordAuthenticationFilter handles login
   - FilterSecurityInterceptor checks authorization
   - ExceptionTranslationFilter handles errors

2. **Authentication vs Authorization**
   - Authentication = Who are you? (Login)
   - Authorization = What can you do? (Access control)

3. **Password Security**
   - Never store plain text passwords
   - Use BCrypt or similar strong hashing
   - Each password has unique salt

4. **Session Management**
   - JSESSIONID cookie identifies session
   - SecurityContext stored in session
   - Session expires after inactivity

5. **Role-Based Access Control**
   - Roles are high-level (ADMIN, USER)
   - Authorities are fine-grained (READ, WRITE)
   - Can use both URL-level and method-level security

### 📝 Quick Reference

```
Login Flow:
User → Filter Chain → AuthenticationManager → UserDetailsService 
→ PasswordEncoder → Authentication Created → Session Created

Access Flow:
Request → Load Session → Check Authorization → Execute Method → Response

Denied Flow:
Request → No Auth/Insufficient Role → Exception → 403 or Redirect to Login
```

---

## Practice Questions

Try explaining these scenarios:

1. What happens when a user logs in with wrong password?
2. How does Spring Security handle concurrent sessions?
3. What's the difference between hasRole() and hasAuthority()?
4. How would you implement "Remember Me" functionality?
5. What's CSRF and how does Spring Security protect against it?

---

**Pro Tip for Interviews:** Always explain the flow step-by-step, mention the specific components involved, and explain why each step is necessary. Use real examples from your code!

Good luck with your interviews! 🚀