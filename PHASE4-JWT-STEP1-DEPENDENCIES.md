# Phase 4 - Step 1: Understanding JWT Dependencies 🔐

## 🎯 What We're Doing in This Step

Adding JWT (JSON Web Token) dependencies to enable token-based authentication.

---

## 📚 What is JWT?

### Simple Explanation:
JWT is like a **digital passport** that proves who you are without needing to check with the server every time.

### How It Works:
```
1. User logs in with username/password
2. Server creates a JWT token (like a signed passport)
3. User stores token (usually in browser)
4. For every request, user sends token
5. Server verifies token signature
6. If valid, user is authenticated
```

### JWT vs Session (Form-Based):

| Aspect | Form-Based (Phase 3) | JWT (Phase 4) |
|--------|---------------------|---------------|
| **Storage** | Server (Session) | Client (Token) |
| **State** | Stateful | Stateless |
| **Scalability** | Limited | Excellent |
| **Mobile Apps** | Difficult | Easy |
| **Microservices** | Complex | Simple |

---

## 🔍 JWT Structure

A JWT token looks like this:
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

It has **3 parts** separated by dots:

### Part 1: Header (Red)
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```
- Algorithm used for signing
- Type of token

### Part 2: Payload (Purple)
```json
{
  "sub": "user",
  "roles": ["USER"],
  "iat": 1516239022,
  "exp": 1516242622
}
```
- User information
- Roles/permissions
- Issued at time
- Expiration time

### Part 3: Signature (Blue)
```
HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  secret
)
```
- Ensures token hasn't been tampered with
- Created using secret key

---

## 📦 Dependencies We're Adding

### 1. JJWT (Java JWT Library)

**What it does:**
- Creates JWT tokens
- Parses JWT tokens
- Validates signatures
- Handles expiration

**Why we need it:**
- Industry standard JWT library for Java
- Easy to use
- Well maintained
- Secure

### 2. JJWT API
- Core interfaces and classes

### 3. JJWT Implementation
- Actual implementation of JWT operations

### 4. JJWT Jackson
- JSON processing for JWT
- Converts Java objects to/from JSON

---

## 🔧 What Changes in pom.xml

We're adding these dependencies:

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

---

## 🎓 Understanding Each Dependency

### jjwt-api (Compile Time)
```java
// You'll use these classes in your code
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.SignatureAlgorithm;
```

**Purpose:**
- Provides interfaces and classes you code against
- Available at compile time
- Defines the contract

### jjwt-impl (Runtime)
```xml
<scope>runtime</scope>
```

**Purpose:**
- Actual implementation of JWT operations
- Only needed when running the application
- Not needed for compilation

### jjwt-jackson (Runtime)
```xml
<scope>runtime</scope>
```

**Purpose:**
- JSON serialization/deserialization
- Converts JWT payload to/from JSON
- Uses Jackson library

---

## 🔄 What Happens After Adding Dependencies

### 1. Maven Downloads Libraries
```bash
mvn clean install
```
- Downloads JJWT libraries
- Adds them to classpath
- Makes them available to your code

### 2. You Can Now Use JWT Classes
```java
// Create JWT token
String token = Jwts.builder()
    .setSubject("user")
    .signWith(key)
    .compact();

// Parse JWT token
Claims claims = Jwts.parserBuilder()
    .setSigningKey(key)
    .build()
    .parseClaimsJws(token)
    .getBody();
```

---

## 📊 Comparison: Before vs After

### Before (Phase 3 - Form-Based):
```
Dependencies:
├── spring-boot-starter-web
├── spring-boot-starter-security
└── spring-boot-devtools

Authentication:
├── Form login
├── Session-based
└── Server stores user state
```

### After (Phase 4 - JWT):
```
Dependencies:
├── spring-boot-starter-web
├── spring-boot-starter-security
├── spring-boot-devtools
└── jjwt (NEW - for JWT)

Authentication:
├── Token-based
├── Stateless
└── Client stores token
```

---

## 🎯 What You'll Learn

### In This Step:
- ✅ What JWT is and why it's used
- ✅ JWT structure (Header, Payload, Signature)
- ✅ Difference between JWT and session-based auth
- ✅ What JJWT library provides
- ✅ How to add JWT dependencies

### In Next Steps:
- Creating JWT tokens
- Validating JWT tokens
- Extracting user information from tokens
- Configuring Spring Security for JWT

---

## 🚀 Ready to Add Dependencies?

After adding these dependencies, you'll be able to:
1. ✅ Create JWT tokens when user logs in
2. ✅ Validate JWT tokens on each request
3. ✅ Extract user information from tokens
4. ✅ Implement stateless authentication

---

## 💡 Key Concepts to Remember

### 1. Stateless vs Stateful

**Stateful (Form-Based):**
```
User logs in → Server creates session → Stores in memory/database
Every request → Server checks session → Validates user
```

**Stateless (JWT):**
```
User logs in → Server creates JWT → Sends to client
Every request → Client sends JWT → Server validates signature
No server-side storage needed!
```

### 2. JWT Benefits

- ✅ **Scalable** - No server-side session storage
- ✅ **Mobile-friendly** - Easy to use in mobile apps
- ✅ **Microservices** - Share authentication across services
- ✅ **Stateless** - Server doesn't need to remember users

### 3. JWT Security

- ✅ **Signed** - Can't be tampered with
- ✅ **Expiration** - Tokens expire automatically
- ✅ **Secret Key** - Only server can create valid tokens
- ✅ **HTTPS** - Always use HTTPS in production

---

## 📝 Next Steps Preview

After adding dependencies, we'll create:

1. **JwtTokenProvider** - Creates and validates tokens
2. **JwtAuthenticationFilter** - Intercepts requests and validates JWT
3. **AuthenticationController** - Login endpoint that returns JWT
4. **Updated SecurityConfig** - Configure for stateless JWT

---

**Ready to add the dependencies? Let's proceed!** 🚀