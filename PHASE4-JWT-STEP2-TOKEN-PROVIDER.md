# Phase 4 - Step 2: JWT Token Provider 🎫

## 🎯 What We're Doing in This Step

Creating a **JwtTokenProvider** class that handles all JWT operations:
- Generating JWT tokens
- Validating JWT tokens
- Extracting information from tokens
- Checking token expiration

---

## 📚 Understanding JWT Token Provider

### What is a Token Provider?

Think of it as a **Token Factory and Validator**:
- **Factory:** Creates JWT tokens when users login
- **Validator:** Checks if tokens are valid and not expired
- **Extractor:** Gets user information from tokens

### Real-World Analogy:

```
Token Provider = Passport Office

Creating Token = Issuing a passport
├── Add user information (name, roles)
├── Set expiration date
├── Sign with secret key (official stamp)
└── Return the passport (JWT token)

Validating Token = Checking a passport
├── Verify signature (is stamp authentic?)
├── Check expiration (is it still valid?)
├── Extract information (who is this person?)
└── Allow or deny entry
```

---

## 🔧 What the JwtTokenProvider Does

### 1. **Generate Token**
```java
String token = jwtTokenProvider.generateToken(username);
```

**What happens:**
```
Input: "user"
↓
Create JWT with:
├── Subject: "user"
├── Issued At: 2024-01-15 10:00:00
├── Expiration: 2024-01-15 11:00:00 (1 hour later)
└── Signature: (signed with secret key)
↓
Output: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 2. **Validate Token**
```java
boolean isValid = jwtTokenProvider.validateToken(token);
```

**What happens:**
```
Input: JWT token
↓
Check:
├── Is signature valid? ✅
├── Is token expired? ✅
├── Is token malformed? ✅
└── Is token null/empty? ✅
↓
Output: true/false
```

### 3. **Extract Username**
```java
String username = jwtTokenProvider.getUsernameFromToken(token);
```

**What happens:**
```
Input: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
↓
Parse token
↓
Extract subject (username)
↓
Output: "user"
```

---

## 🔑 Key Components

### 1. **Secret Key**

```java
private String jwtSecret = "mySecretKeyForJWTTokenGenerationAndValidation123456789";
```

**What it is:**
- A secret string used to sign tokens
- Like a password that only the server knows
- Used to verify token authenticity

**Why important:**
- ✅ Prevents token tampering
- ✅ Only server can create valid tokens
- ✅ Ensures security

**Security Note:**
```
❌ BAD: Hardcoded in code (what we're doing for learning)
✅ GOOD: Store in environment variable (production)

Production:
jwtSecret = System.getenv("JWT_SECRET");
```

### 2. **Expiration Time**

```java
private long jwtExpirationMs = 3600000; // 1 hour in milliseconds
```

**What it is:**
- How long the token is valid
- After this time, token expires
- User must login again

**Why important:**
- ✅ Security - limits token lifetime
- ✅ Reduces risk if token is stolen
- ✅ Forces periodic re-authentication

**Common Values:**
```
15 minutes = 900000 ms (high security)
1 hour = 3600000 ms (balanced)
24 hours = 86400000 ms (convenience)
7 days = 604800000 ms (remember me)
```

### 3. **Signing Algorithm**

```java
SignatureAlgorithm.HS256
```

**What it is:**
- HMAC with SHA-256
- Symmetric key algorithm
- Same key for signing and verifying

**Why HS256:**
- ✅ Fast and efficient
- ✅ Secure for most applications
- ✅ Widely supported

---

## 📊 Token Lifecycle

### Complete Flow:

```
1. User Login
   ↓
2. Generate Token
   username: "user"
   issued: 10:00 AM
   expires: 11:00 AM
   signature: (signed)
   ↓
3. Return Token to Client
   "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
   ↓
4. Client Stores Token
   localStorage/sessionStorage
   ↓
5. Client Sends Token with Requests
   Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
   ↓
6. Server Validates Token
   ├── Check signature ✅
   ├── Check expiration ✅
   └── Extract username ✅
   ↓
7. Process Request
   User authenticated as "user"
   ↓
8. Token Expires (after 1 hour)
   ↓
9. Client Must Login Again
```

---

## 🔍 Method Breakdown

### Method 1: generateToken()

```java
public String generateToken(String username) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + jwtExpirationMs);
    
    return Jwts.builder()
        .setSubject(username)           // Who is this token for?
        .setIssuedAt(now)               // When was it created?
        .setExpiration(expiryDate)      // When does it expire?
        .signWith(getSigningKey())      // Sign with secret key
        .compact();                     // Build the token string
}
```

**Step by step:**
1. Get current time
2. Calculate expiration time (now + 1 hour)
3. Build JWT with:
   - Subject (username)
   - Issue time
   - Expiration time
   - Signature
4. Return token as string

### Method 2: getUsernameFromToken()

```java
public String getUsernameFromToken(String token) {
    Claims claims = Jwts.parserBuilder()
        .setSigningKey(getSigningKey())  // Use same key to verify
        .build()
        .parseClaimsJws(token)           // Parse and verify token
        .getBody();                      // Get the payload
    
    return claims.getSubject();          // Extract username
}
```

**Step by step:**
1. Create parser with signing key
2. Parse the token (verifies signature)
3. Get claims (payload data)
4. Extract subject (username)
5. Return username

### Method 3: validateToken()

```java
public boolean validateToken(String token) {
    try {
        Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token);      // This throws exception if invalid
        return true;                     // If no exception, token is valid
    } catch (JwtException e) {
        return false;                    // Token is invalid
    }
}
```

**What it checks:**
1. ✅ Signature is valid (not tampered)
2. ✅ Token is not expired
3. ✅ Token format is correct
4. ✅ Token is not null/empty

---

## 🎓 Understanding the Code

### Secret Key Generation

```java
private Key getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
    return Keys.hmacShaKeyFor(keyBytes);
}
```

**What this does:**
1. Converts secret string to bytes
2. Creates cryptographic key
3. Used for signing and verifying

**Why needed:**
- JWT library needs Key object, not String
- Ensures proper key format
- Provides cryptographic security

### Claims Explained

```java
Claims claims = parseToken(token);
```

**What are Claims?**
- Data stored in JWT payload
- Key-value pairs
- Contains user information

**Standard Claims:**
```java
claims.getSubject()      // Username
claims.getIssuedAt()     // When token was created
claims.getExpiration()   // When token expires
claims.getId()           // Unique token ID
```

**Custom Claims (can add):**
```java
.claim("roles", ["USER", "ADMIN"])
.claim("email", "user@example.com")
```

---

## 🔒 Security Considerations

### 1. **Secret Key Security**

```java
// ❌ BAD - Hardcoded (learning only)
private String jwtSecret = "mySecret123";

// ✅ GOOD - Environment variable (production)
private String jwtSecret = System.getenv("JWT_SECRET");

// ✅ BETTER - Configuration file (production)
@Value("${jwt.secret}")
private String jwtSecret;
```

### 2. **Token Expiration**

```java
// ❌ TOO LONG - Security risk
private long jwtExpirationMs = 2592000000L; // 30 days

// ✅ BALANCED - Good for most apps
private long jwtExpirationMs = 3600000L; // 1 hour

// ✅ HIGH SECURITY - Banking apps
private long jwtExpirationMs = 900000L; // 15 minutes
```

### 3. **Error Handling**

```java
// ✅ GOOD - Catch specific exceptions
try {
    validateToken(token);
} catch (ExpiredJwtException e) {
    // Token expired
} catch (MalformedJwtException e) {
    // Token format invalid
} catch (SignatureException e) {
    // Signature verification failed
}
```

---

## 📝 What You'll Learn

### In This Step:
- ✅ How JWT tokens are created
- ✅ How to sign tokens with secret key
- ✅ How to validate token signatures
- ✅ How to extract user information
- ✅ How to handle token expiration

### Key Concepts:
1. **Token Generation** - Creating secure tokens
2. **Token Validation** - Verifying authenticity
3. **Claims Extraction** - Getting user data
4. **Expiration Handling** - Time-based security

---

## 🎯 Comparison: Form-Based vs JWT

### Form-Based (Phase 3):
```java
// User logs in
Authentication auth = authenticate(username, password);

// Store in session
SecurityContextHolder.getContext().setAuthentication(auth);

// Session stored on server
HttpSession session = request.getSession();
session.setAttribute("SPRING_SECURITY_CONTEXT", context);

// Client gets JSESSIONID cookie
```

### JWT (Phase 4):
```java
// User logs in
Authentication auth = authenticate(username, password);

// Generate JWT token
String token = jwtTokenProvider.generateToken(username);

// Return token to client
return ResponseEntity.ok(new JwtResponse(token));

// Client stores token
localStorage.setItem("token", token);

// No server-side storage!
```

---

## 🚀 After This Step

You'll have:
- ✅ JwtTokenProvider class
- ✅ Token generation capability
- ✅ Token validation capability
- ✅ Username extraction capability

Next steps will use this provider to:
- Create authentication filter
- Validate tokens on each request
- Extract user information
- Secure endpoints

---

## 💡 Key Takeaways

### 1. **Token Provider is Central**
- All JWT operations go through it
- Single source of truth for tokens
- Reusable across application

### 2. **Security Through Signing**
- Secret key ensures authenticity
- Signature prevents tampering
- Only server can create valid tokens

### 3. **Stateless Authentication**
- No server-side storage
- Token contains all information
- Scalable and efficient

### 4. **Time-Based Security**
- Tokens expire automatically
- Limits damage if stolen
- Forces periodic re-authentication

---

**Ready to create the JwtTokenProvider class!** 🚀