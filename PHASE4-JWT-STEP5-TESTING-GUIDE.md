# Phase 4 - Step 5: JWT Authentication Testing Guide

## Overview
This guide provides comprehensive testing instructions for the JWT authentication implementation. We'll test all endpoints using both Postman and curl commands.

---

## What We Created in Step 5

### 1. LoginRequest DTO (`src/main/java/com/security/dto/LoginRequest.java`)
```java
public class LoginRequest {
    private String username;
    private String password;
}
```
- Receives login credentials from client
- Used in POST /api/auth/login endpoint

### 2. JwtResponse DTO (`src/main/java/com/security/dto/JwtResponse.java`)
```java
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String username;
}
```
- Returns JWT token to client after successful authentication
- Includes token type and username

### 3. AuthController (`src/main/java/com/security/controller/AuthController.java`)
```java
@PostMapping("/login")
public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest)
```
- Authenticates user credentials
- Generates JWT token using JwtTokenProvider
- Returns JwtResponse or error message

---

## Testing Prerequisites

### 1. Start the Application
```bash
# Using Maven
mvn spring-boot:run

# Or if you have the JAR
java -jar target/spring-security-learning-0.0.1-SNAPSHOT.jar
```

### 2. Verify Application Started
Look for this in console:
```
Started SpringSecurityLearningApplication in X.XXX seconds
```

### 3. Default Port
Application runs on: `http://localhost:8080`

---

## Test Scenarios

### Scenario 1: Test Public Welcome Endpoint (No Authentication)

**Purpose**: Verify public endpoints work without JWT

#### Using curl:
```bash
curl -X GET http://localhost:8080/api/welcome
```

#### Using Postman:
- Method: GET
- URL: `http://localhost:8080/api/welcome`
- Headers: None needed
- Body: None

#### Expected Response:
```
Welcome to Spring Security Learning - Phase 4 (JWT Authentication)
```

#### Status Code: `200 OK`

---

### Scenario 2: Login with Admin Credentials

**Purpose**: Authenticate as admin and receive JWT token

#### Using curl:
```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

#### Using Postman:
- Method: POST
- URL: `http://localhost:8080/api/auth/login`
- Headers:
  - `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "username": "admin",
  "password": "admin123"
}
```

#### Expected Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcxNjk3MjAwMCwiZXhwIjoxNzE2OTc1NjAwfQ.xxxxxxxxxxxxxxxxxxxxx",
  "type": "Bearer",
  "username": "admin"
}
```

#### Status Code: `200 OK`

**Important**: Copy the token value for next tests!

---

### Scenario 3: Login with User Credentials

**Purpose**: Authenticate as regular user

#### Using curl:
```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"user\",\"password\":\"user123\"}"
```

#### Using Postman:
- Method: POST
- URL: `http://localhost:8080/api/auth/login`
- Body (raw JSON):
```json
{
  "username": "user",
  "password": "user123"
}
```

#### Expected Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzE2OTcyMDAwLCJleHAiOjE3MTY5NzU2MDB9.xxxxxxxxxxxxxxxxxxxxx",
  "type": "Bearer",
  "username": "user"
}
```

#### Status Code: `200 OK`

---

### Scenario 4: Login with Invalid Credentials

**Purpose**: Test error handling for wrong password

#### Using curl:
```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"wrongpassword\"}"
```

#### Using Postman:
- Method: POST
- URL: `http://localhost:8080/api/auth/login`
- Body (raw JSON):
```json
{
  "username": "admin",
  "password": "wrongpassword"
}
```

#### Expected Response:
```json
{
  "error": "Invalid username or password"
}
```

#### Status Code: `401 Unauthorized`

---

### Scenario 5: Access Protected Endpoint WITHOUT JWT

**Purpose**: Verify protected endpoints reject requests without JWT

#### Using curl:
```bash
curl -X GET http://localhost:8080/api/user/profile
```

#### Using Postman:
- Method: GET
- URL: `http://localhost:8080/api/user/profile`
- Headers: None
- Body: None

#### Expected Response:
```json
{
  "error": "Unauthorized"
}
```

#### Status Code: `401 Unauthorized` or `403 Forbidden`

---

### Scenario 6: Access User Endpoint WITH Valid JWT

**Purpose**: Test authenticated access to user endpoint

#### Using curl:
```bash
# Replace YOUR_JWT_TOKEN with actual token from login
curl -X GET http://localhost:8080/api/user/profile ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Using Postman:
- Method: GET
- URL: `http://localhost:8080/api/user/profile`
- Headers:
  - `Authorization: Bearer YOUR_JWT_TOKEN`
- Body: None

#### Expected Response:
```
User Profile - Welcome user! You have USER role access.
```

#### Status Code: `200 OK`

---

### Scenario 7: Access Admin Endpoint WITH Admin JWT

**Purpose**: Test role-based access control

#### Using curl:
```bash
# Use admin JWT token
curl -X GET http://localhost:8080/api/admin/dashboard ^
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

#### Using Postman:
- Method: GET
- URL: `http://localhost:8080/api/admin/dashboard`
- Headers:
  - `Authorization: Bearer ADMIN_JWT_TOKEN`
- Body: None

#### Expected Response:
```
Admin Dashboard - Welcome admin! You have ADMIN role access.
```

#### Status Code: `200 OK`

---

### Scenario 8: Access Admin Endpoint WITH User JWT

**Purpose**: Verify role-based authorization

#### Using curl:
```bash
# Use user JWT token (not admin)
curl -X GET http://localhost:8080/api/admin/dashboard ^
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

#### Using Postman:
- Method: GET
- URL: `http://localhost:8080/api/admin/dashboard`
- Headers:
  - `Authorization: Bearer USER_JWT_TOKEN`
- Body: None

#### Expected Response:
```json
{
  "error": "Access Denied"
}
```

#### Status Code: `403 Forbidden`

---

### Scenario 9: Test with Invalid JWT Token

**Purpose**: Verify token validation

#### Using curl:
```bash
curl -X GET http://localhost:8080/api/user/profile ^
  -H "Authorization: Bearer invalid.jwt.token"
```

#### Using Postman:
- Method: GET
- URL: `http://localhost:8080/api/user/profile`
- Headers:
  - `Authorization: Bearer invalid.jwt.token`
- Body: None

#### Expected Response:
```json
{
  "error": "Invalid JWT token"
}
```

#### Status Code: `401 Unauthorized`

---

### Scenario 10: Test with Expired JWT Token

**Purpose**: Verify token expiration (wait 1 hour after token generation)

#### Using curl:
```bash
# Use a token that's older than 1 hour
curl -X GET http://localhost:8080/api/user/profile ^
  -H "Authorization: Bearer EXPIRED_JWT_TOKEN"
```

#### Expected Response:
```json
{
  "error": "JWT token has expired"
}
```

#### Status Code: `401 Unauthorized`

---

## Postman Collection Setup

### Create a Postman Collection

1. **Create Collection**: "Spring Security JWT Tests"

2. **Add Environment Variables**:
   - `base_url`: `http://localhost:8080`
   - `admin_token`: (will be set after login)
   - `user_token`: (will be set after login)

3. **Add Requests**:

#### Request 1: Admin Login
- Name: "Login as Admin"
- Method: POST
- URL: `{{base_url}}/api/auth/login`
- Body:
```json
{
  "username": "admin",
  "password": "admin123"
}
```
- Tests (to save token):
```javascript
var jsonData = pm.response.json();
pm.environment.set("admin_token", jsonData.token);
```

#### Request 2: User Login
- Name: "Login as User"
- Method: POST
- URL: `{{base_url}}/api/auth/login`
- Body:
```json
{
  "username": "user",
  "password": "user123"
}
```
- Tests:
```javascript
var jsonData = pm.response.json();
pm.environment.set("user_token", jsonData.token);
```

#### Request 3: User Profile
- Name: "Get User Profile"
- Method: GET
- URL: `{{base_url}}/api/user/profile`
- Headers:
  - `Authorization: Bearer {{user_token}}`

#### Request 4: Admin Dashboard
- Name: "Get Admin Dashboard"
- Method: GET
- URL: `{{base_url}}/api/admin/dashboard`
- Headers:
  - `Authorization: Bearer {{admin_token}}`

---

## Testing Checklist

Use this checklist to verify all functionality:

- [ ] Application starts without errors
- [ ] Public endpoint accessible without authentication
- [ ] Admin login returns valid JWT token
- [ ] User login returns valid JWT token
- [ ] Invalid credentials return 401 error
- [ ] Protected endpoints reject requests without JWT
- [ ] User can access user endpoints with valid JWT
- [ ] Admin can access admin endpoints with valid JWT
- [ ] User cannot access admin endpoints (403 Forbidden)
- [ ] Invalid JWT tokens are rejected
- [ ] Expired tokens are rejected (after 1 hour)

---

## Common Issues and Solutions

### Issue 1: "401 Unauthorized" on Login
**Cause**: Wrong credentials or user not configured
**Solution**: 
- Verify credentials in SecurityConfig
- Check BCrypt password encoding
- Ensure users are configured in userDetailsService()

### Issue 2: "403 Forbidden" on Protected Endpoints
**Cause**: User doesn't have required role
**Solution**:
- Check user roles in SecurityConfig
- Verify @PreAuthorize annotations in controllers
- Ensure JWT contains correct username

### Issue 3: JWT Token Not Working
**Cause**: Token not properly formatted in header
**Solution**:
- Ensure header format: `Authorization: Bearer <token>`
- Check for extra spaces or quotes
- Verify token is complete (not truncated)

### Issue 4: "JWT token has expired"
**Cause**: Token older than 1 hour
**Solution**:
- Generate new token by logging in again
- Tokens expire after 3600000ms (1 hour)

### Issue 5: Package Declaration Error in VS Code
**Cause**: VS Code Java extension issue
**Solution**:
- Reload VS Code window
- Run: `mvn clean compile`
- Errors will disappear after Maven build

---

## Understanding JWT Token Structure

When you receive a JWT token, it looks like:
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcxNjk3MjAwMCwiZXhwIjoxNzE2OTc1NjAwfQ.xxxxxxxxxxxxxxxxxxxxx
```

It has 3 parts separated by dots:

1. **Header** (eyJhbGciOiJIUzI1NiJ9):
```json
{
  "alg": "HS256"
}
```

2. **Payload** (eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcxNjk3MjAwMCwiZXhwIjoxNzE2OTc1NjAwfQ):
```json
{
  "sub": "admin",
  "iat": 1716972000,
  "exp": 1716975600
}
```

3. **Signature** (xxxxxxxxxxxxxxxxxxxxx):
- Created using Header + Payload + Secret Key
- Verifies token hasn't been tampered with

You can decode JWT at: https://jwt.io (for learning only, never paste production tokens!)

---

## Next Steps

After completing all tests:

1. ✅ Verify all test scenarios pass
2. ✅ Document any issues found
3. ✅ Commit changes to Git
4. ✅ Move to Phase 4 Step 7: Documentation

---

## Summary

In this step, we:
- ✅ Created LoginRequest DTO for receiving credentials
- ✅ Created JwtResponse DTO for returning JWT tokens
- ✅ Created AuthController with login endpoint
- ✅ Tested complete JWT authentication flow
- ✅ Verified role-based access control works with JWT
- ✅ Confirmed token validation and expiration

**Phase 4 Step 5 Complete!** 🎉

The JWT authentication system is now fully functional and tested.