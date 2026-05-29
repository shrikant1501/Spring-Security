# Phase 2: Understanding Default Spring Security Behavior 🔐

## What Changed?

We added the Spring Security dependency to `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

## 🎯 What Happens Now?

### Automatic Security Configuration

Spring Security's **auto-configuration** kicks in and does the following:

1. **All endpoints are now secured** - Every HTTP endpoint requires authentication
2. **Default login page** - Spring Security provides a built-in login form at `/login`
3. **Auto-generated password** - A random password is generated at startup
4. **Default username** - The username is `user`

### 🔍 How to Find the Generated Password

When you run the application, look for this line in the console:

```
Using generated security password: 8e557245-73e2-4286-969a-ff57fe326d75
```

**Important:** This password changes every time you restart the application!

## 🧪 Testing the Secured Application

### Step 1: Start the Application

```bash
mvn spring-boot:run
```

### Step 2: Try to Access an Endpoint

Open your browser and go to:
```
http://localhost:8080/api/welcome
```

**What happens?**
- You are automatically redirected to `/login`
- You see Spring Security's default login page

### Step 3: Login

Use these credentials:
- **Username:** `user`
- **Password:** (copy from console logs)

### Step 4: After Login

- You'll be redirected to the original URL you requested
- You can now access all endpoints
- Your session is maintained via cookies

## 📊 What Spring Security Does Behind the Scenes

### 1. Security Filter Chain
Spring Security adds a chain of filters that intercept every request:
- Authentication filters
- Authorization filters
- CSRF protection
- Session management
- And more...

### 2. Default Security Configuration
```java
// This is what Spring Boot auto-configures for you:
- Form-based login enabled
- HTTP Basic authentication enabled
- All endpoints require authentication
- CSRF protection enabled
- Session management enabled
```

### 3. UserDetailsService
Spring Security creates a default in-memory user:
- Username: `user`
- Password: randomly generated
- Role: `USER`

## 🔐 Key Concepts Introduced

### Authentication
- **Who are you?**
- Verifying the identity of a user
- Default: username/password

### Authorization
- **What can you do?**
- Determining what an authenticated user can access
- Default: All authenticated users can access everything

### Session Management
- After login, Spring Security creates a session
- Session ID stored in a cookie (JSESSIONID)
- Subsequent requests use this session

## 🚪 Logout

To logout, navigate to:
```
http://localhost:8080/logout
```

You'll see a logout confirmation page.

## 📝 Important Notes

### Pros of Default Configuration:
✅ Zero configuration needed
✅ Immediate security for all endpoints
✅ Good for quick prototyping
✅ Follows security best practices

### Cons of Default Configuration:
❌ Random password is not practical
❌ Only one user
❌ Can't customize easily
❌ Not suitable for production

## 🎓 What You Learned

1. ✅ How to add Spring Security dependency
2. ✅ Spring Security auto-configuration behavior
3. ✅ Default login mechanism
4. ✅ How authentication works
5. ✅ Session-based security

## 🔜 Next Steps (Phase 3)

In the next phase, we will:
1. Create custom security configuration
2. Define our own users in memory
3. Set custom passwords
4. Understand SecurityFilterChain
5. Configure which endpoints need authentication

## 💡 Try This

### Experiment 1: Access Different Endpoints
Try accessing all three endpoints after login:
- http://localhost:8080/api/welcome
- http://localhost:8080/api/info
- http://localhost:8080/api/health

All should work after authentication!

### Experiment 2: Open in Incognito
Open the same URL in an incognito/private window. You'll need to login again because there's no session cookie.

### Experiment 3: Check the Session Cookie
Open browser DevTools → Application/Storage → Cookies
Look for `JSESSIONID` - this is your session identifier!

---

**Ready for Phase 3?** Let me know when you want to create custom security configuration! 🚀