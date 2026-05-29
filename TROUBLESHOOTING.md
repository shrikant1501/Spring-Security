# Troubleshooting Guide - Phase 4 JWT Implementation

## Issues Fixed During Implementation

This document explains the issues encountered during Phase 4 implementation and how they were resolved.

---

## Issue 1: JJWT API Compatibility Error

### Problem
```
[ERROR] cannot find symbol
  symbol:   method parserBuilder()
  location: class io.jsonwebtoken.Jwts
```

### Root Cause
The code was using `parserBuilder()` which is from an older JJWT API. JJWT 0.12.3 uses a different API with `parser()` instead.

### Solution
Updated `JwtTokenProvider.java` to use the correct JJWT 0.12.3 API:

**Before (Incorrect)**:
```java
Claims claims = Jwts.parserBuilder()
        .setSigningKey(getSigningKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
```

**After (Correct)**:
```java
Claims claims = Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
```

### Key Changes:
1. `parserBuilder()` → `parser()`
2. `setSigningKey()` → `verifyWith()`
3. `parseClaimsJws()` → `parseSignedClaims()`
4. `getBody()` → `getPayload()`
5. `setSubject()` → `subject()`
6. `setIssuedAt()` → `issuedAt()`
7. `setExpiration()` → `expiration()`
8. `signWith(key, algorithm)` → `signWith(key)`

### Files Modified:
- `src/main/java/com/security/security/JwtTokenProvider.java`

---

## Issue 2: Circular Dependency Error

### Problem
```
Error creating bean with name 'jwtAuthenticationFilter': 
Unsatisfied dependency expressed through field 'userDetailsService': 
Error creating bean with name 'securityConfig': 
Unsatisfied dependency expressed through field 'jwtAuthenticationFilter': 
Error creating bean with name 'jwtAuthenticationFilter': 
Requested bean is currently in creation: Is there an unresolvable circular reference?
```

### Root Cause
Circular dependency between beans:
- `SecurityConfig` autowires `JwtAuthenticationFilter`
- `JwtAuthenticationFilter` autowires `UserDetailsService`
- `UserDetailsService` is created by `SecurityConfig`

This creates a circular reference: SecurityConfig → JwtAuthenticationFilter → UserDetailsService → SecurityConfig

### Solution
Changed from field injection to constructor injection in `JwtAuthenticationFilter` and method parameter injection in `SecurityConfig`.

**Before (Field Injection - Causes Circular Dependency)**:
```java
// In JwtAuthenticationFilter
@Autowired
private JwtTokenProvider jwtTokenProvider;

@Autowired
private UserDetailsService userDetailsService;

// In SecurityConfig
@Autowired
private JwtAuthenticationFilter jwtAuthenticationFilter;
```

**After (Constructor/Method Injection - Resolves Circular Dependency)**:
```java
// In JwtAuthenticationFilter - Constructor Injection
private final JwtTokenProvider jwtTokenProvider;
private final UserDetailsService userDetailsService;

public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, 
                               UserDetailsService userDetailsService) {
    this.jwtTokenProvider = jwtTokenProvider;
    this.userDetailsService = userDetailsService;
}

// In SecurityConfig - Method Parameter Injection
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http, 
                                               JwtAuthenticationFilter jwtAuthenticationFilter) 
        throws Exception {
    // Use jwtAuthenticationFilter parameter
}
```

### Why This Works:
1. **Constructor Injection**: Spring can resolve dependencies more intelligently
2. **Method Parameter Injection**: Bean is passed as parameter, not autowired as field
3. **Lazy Resolution**: Spring can create beans in the correct order

### Files Modified:
- `src/main/java/com/security/security/JwtAuthenticationFilter.java`
- `src/main/java/com/security/config/SecurityConfig.java`

---

## Issue 3: Secret Key Encoding

### Problem
Initial implementation tried to Base64 decode the secret key, but the secret was a plain string.

### Solution
Changed to use the secret string bytes directly:

**Before**:
```java
private Key getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
    return Keys.hmacShaKeyFor(keyBytes);
}
```

**After**:
```java
private SecretKey getSigningKey() {
    byte[] keyBytes = jwtSecret.getBytes();
    return Keys.hmacShaKeyFor(keyBytes);
}
```

### Files Modified:
- `src/main/java/com/security/security/JwtTokenProvider.java`

---

## Common Spring Boot Issues and Solutions

### Issue: "Cannot find symbol" errors in IDE

**Cause**: IDE hasn't recognized Maven dependencies yet

**Solution**:
```bash
# Reload Maven project
mvn clean install

# Or in IDE:
# IntelliJ: Right-click pom.xml → Maven → Reload Project
# Eclipse: Right-click project → Maven → Update Project
# VS Code: Reload window (Ctrl+Shift+P → Reload Window)
```

---

### Issue: Application fails to start with "Port already in use"

**Cause**: Another application is using port 8080

**Solution**:
```bash
# Option 1: Kill process on port 8080 (Windows)
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Option 2: Change port in application.properties
server.port=8081
```

---

### Issue: "Access Denied" even with valid JWT

**Cause**: User doesn't have required role

**Solution**:
1. Check JWT token contains correct username
2. Verify user has required role in SecurityConfig
3. Check @PreAuthorize annotation matches user's role
4. Ensure role names match (ROLE_ADMIN vs ADMIN)

---

### Issue: JWT token validation fails

**Possible Causes**:
1. Token expired (default: 1 hour)
2. Secret key mismatch
3. Token format incorrect
4. Token signature invalid

**Solution**:
```bash
# Test token at jwt.io
# Check expiration time
# Verify secret key in application.properties
# Ensure "Bearer " prefix in Authorization header
```

---

## Best Practices Learned

### 1. Dependency Injection
✅ **Use Constructor Injection** instead of Field Injection
- Easier to test
- Makes dependencies explicit
- Avoids circular dependencies
- Immutable dependencies (final fields)

### 2. API Version Compatibility
✅ **Always check library documentation** for correct API usage
- JJWT 0.12.x uses different API than 0.11.x
- Read migration guides when upgrading
- Test after dependency updates

### 3. Error Handling
✅ **Catch specific exceptions** instead of generic Exception
- Provides better error messages
- Easier to debug
- Better user experience

### 4. Security Configuration
✅ **Use method parameter injection** for beans in @Bean methods
- Avoids circular dependencies
- Cleaner code
- Better Spring bean lifecycle management

---

## Testing Checklist

After fixing issues, verify:

- [ ] Application starts without errors
- [ ] Login endpoint returns JWT token
- [ ] JWT token can be decoded at jwt.io
- [ ] Protected endpoints accept valid JWT
- [ ] Invalid JWT tokens are rejected
- [ ] Expired tokens are rejected
- [ ] Role-based access control works
- [ ] Public endpoints accessible without JWT

---

## Git Commits for Fixes

```bash
# View fix commits
git log --oneline --grep="Fixed"

# Expected output:
18a9359 Fixed: JJWT 0.12.3 API compatibility and circular dependency
b7721ce Phase 4 Complete: JWT Authentication - Fixed secret key handling
```

---

## Additional Resources

### JJWT Documentation
- [JJWT GitHub](https://github.com/jwtk/jjwt)
- [JJWT 0.12.x Migration Guide](https://github.com/jwtk/jjwt#migration)

### Spring Security
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Circular Dependencies](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html#beans-dependency-resolution)

### Debugging Tools
- [JWT.io](https://jwt.io) - Decode and verify JWT tokens
- [Postman](https://www.postman.com/) - API testing
- [Spring Boot DevTools](https://docs.spring.io/spring-boot/docs/current/reference/html/using.html#using.devtools) - Hot reload

---

## Summary

All issues have been resolved:
✅ JJWT API updated to 0.12.3 syntax
✅ Circular dependency fixed with constructor injection
✅ Secret key handling corrected
✅ Application compiles and runs successfully

**Current Status**: Phase 4 JWT Authentication is fully functional and ready for testing!

---

**Last Updated**: 2026-05-29  
**Phase**: 4 - JWT Authentication  
**Status**: ✅ All Issues Resolved