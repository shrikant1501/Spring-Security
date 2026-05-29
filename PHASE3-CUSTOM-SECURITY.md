# Phase 3: Custom Security Configuration 🔧

## What Changed?

We created our own security configuration, replacing Spring Security's defaults with custom settings.

## 🎯 Key Components Added

### 1. SecurityConfig Class (`SecurityConfig.java`)

This is the heart of our custom security configuration:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Enables @PreAuthorize annotations
public class SecurityConfig {
    // Custom configuration here
}
```

### 2. Custom Users (In-Memory)

We defined three users with different roles:

| Username | Password | Role | Access Level |
|----------|----------|------|--------------|
| `admin` | `admin123` | ADMIN | Full access to all endpoints |
| `user` | `user123` | USER | Access to user endpoints |
| `guest` | `guest123` | GUEST | Limited access |

### 3. Password Encoding

We use **BCryptPasswordEncoder** - a strong, industry-standard password hashing algorithm:

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

**Why BCrypt?**
- ✅ One-way hashing (cannot be reversed)
- ✅ Includes salt automatically
- ✅ Computationally expensive (protects against brute force)
- ✅ Industry standard

### 4. SecurityFilterChain

Defines which endpoints require authentication:

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/welcome").permitAll()  // Public
            .anyRequest().authenticated()                  // All others need auth
        )
        .formLogin(form -> form.permitAll())
        .logout(logout -> logout.permitAll());
    
    return http.build();
}
```

## 📊 New Endpoints

### Public Endpoints (No Authentication Required)
```
GET /api/welcome  ✅ Anyone can access
```

### Authenticated Endpoints (Login Required)
```
GET /api/info     🔒 Any authenticated user
GET /api/health   🔒 Any authenticated user
```

### User Endpoints (USER or ADMIN role)
```
GET /api/user/profile    🔒 Any authenticated user
GET /api/user/dashboard  🔒 USER or ADMIN role
GET /api/user/settings   🔒 USER or ADMIN role
GET /api/user/whoami     🔒 Any authenticated user
```

### Admin Endpoints (ADMIN role only)
```
GET /api/admin/dashboard  🔐 ADMIN role only
GET /api/admin/users      🔐 ADMIN role only
GET /api/admin/settings   🔐 ADMIN role only
```

## 🔐 Role-Based Access Control (RBAC)

### What is RBAC?

Role-Based Access Control restricts system access based on user roles.

### How We Implemented It

#### Method 1: Using @PreAuthorize Annotation

```java
@GetMapping("/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public String adminDashboard() {
    return "Admin Dashboard";
}
```

#### Method 2: Using SecurityFilterChain

```java
.requestMatchers("/api/welcome").permitAll()
.requestMatchers("/api/admin/**").hasRole("ADMIN")
.anyRequest().authenticated()
```

### Role Hierarchy

```
ADMIN > USER > GUEST
```

- **ADMIN**: Can access everything
- **USER**: Can access user endpoints
- **GUEST**: Limited access

## 🧪 Testing the Configuration

### Step 1: Start the Application

```bash
mvn spring-boot:run
```

### Step 2: Test Public Endpoint (No Login)

```bash
curl http://localhost:8080/api/welcome
```

**Expected:** ✅ Success - No authentication required

### Step 3: Test Protected Endpoint (Without Login)

```bash
curl http://localhost:8080/api/info
```

**Expected:** 🔒 Redirected to login page

### Step 4: Login as Different Users

#### Login as Admin
- Username: `admin`
- Password: `admin123`

**Can access:**
- ✅ All `/api/user/*` endpoints
- ✅ All `/api/admin/*` endpoints
- ✅ All public endpoints

#### Login as User
- Username: `user`
- Password: `user123`

**Can access:**
- ✅ All `/api/user/*` endpoints
- ❌ `/api/admin/*` endpoints (403 Forbidden)
- ✅ All public endpoints

#### Login as Guest
- Username: `guest`
- Password: `guest123`

**Can access:**
- ✅ `/api/user/profile` and `/api/user/whoami`
- ❌ Other user endpoints (403 Forbidden)
- ❌ Admin endpoints (403 Forbidden)
- ✅ All public endpoints

## 🔍 Understanding the Code

### UserDetailsService

```java
@Bean
public UserDetailsService userDetailsService() {
    UserDetails admin = User.builder()
            .username("admin")
            .password(passwordEncoder().encode("admin123"))
            .roles("ADMIN")
            .build();
    
    return new InMemoryUserDetailsManager(admin, user, guest);
}
```

**What it does:**
1. Creates user objects with username, password, and roles
2. Encodes passwords using BCrypt
3. Stores users in memory (not in a database)

### @EnableMethodSecurity

```java
@EnableMethodSecurity
```

**What it does:**
- Enables method-level security annotations
- Allows use of `@PreAuthorize`, `@PostAuthorize`, etc.
- Provides fine-grained access control

## 📝 Key Concepts Learned

### 1. Authentication vs Authorization

**Authentication** (Who are you?)
- Verifying user identity
- Login with username/password
- Handled by `UserDetailsService`

**Authorization** (What can you do?)
- Determining access rights
- Role-based permissions
- Handled by `SecurityFilterChain` and `@PreAuthorize`

### 2. Password Encoding

**Never store plain text passwords!**

```java
// ❌ BAD - Plain text
.password("admin123")

// ✅ GOOD - Encoded
.password(passwordEncoder().encode("admin123"))
```

### 3. In-Memory vs Database Authentication

**In-Memory (Current):**
- ✅ Simple for learning/testing
- ✅ No database setup needed
- ❌ Users lost on restart
- ❌ Not for production

**Database (Future phases):**
- ✅ Persistent users
- ✅ Production-ready
- ✅ Can add/remove users dynamically

## 🎓 What You Learned

1. ✅ How to create custom security configuration
2. ✅ How to define custom users with roles
3. ✅ How to use BCrypt password encoding
4. ✅ How to configure SecurityFilterChain
5. ✅ How to implement role-based access control
6. ✅ How to use @PreAuthorize annotation
7. ✅ Difference between authentication and authorization

## 💡 Try This

### Experiment 1: Test Different Users

Login with each user and try accessing different endpoints:

```
http://localhost:8080/api/user/profile
http://localhost:8080/api/admin/dashboard
```

Observe the different access levels!

### Experiment 2: Check Authentication Details

Login and visit:
```
http://localhost:8080/api/user/whoami
```

This shows your current authentication details.

### Experiment 3: Test 403 Forbidden

Login as `user` and try to access:
```
http://localhost:8080/api/admin/dashboard
```

You'll get a 403 Forbidden error because you don't have ADMIN role!

## 🚨 Common Issues

### Issue 1: 403 Forbidden
**Cause:** User doesn't have required role
**Solution:** Login with a user that has the correct role

### Issue 2: Login Loop
**Cause:** Wrong username/password
**Solution:** Check credentials (case-sensitive!)

### Issue 3: Password Not Working
**Cause:** Password encoding mismatch
**Solution:** Ensure password is encoded with BCrypt

## 🔜 Next Steps (Phase 4)

In the next phase, we will:
1. Create a custom login page (HTML/CSS)
2. Customize logout functionality
3. Add "Remember Me" feature
4. Implement custom success/failure handlers
5. Add CSRF token handling

## 📚 Additional Resources

- [Spring Security Architecture](https://spring.io/guides/topicals/spring-security-architecture)
- [BCrypt Password Encoder](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html#authentication-password-storage-bcrypt)
- [Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)

---

**Ready for Phase 4?** Let me know when you want to create a custom login page! 🎨