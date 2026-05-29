# Spring Security Learning Project

A step-by-step guide to learning Spring Boot Security from scratch, progressing from basic setup to advanced JWT authentication.

## 🎯 Project Overview

This project demonstrates professional Spring Security implementation through progressive phases:

- **Phase 1**: Basic Spring Boot setup (no security)
- **Phase 2**: Default Spring Security with auto-generated passwords
- **Phase 3**: Custom form-based authentication with role-based access control
- **Phase 4**: JWT (JSON Web Token) authentication for REST APIs ✅ **CURRENT**

## 📚 Learning Approach

Each phase builds upon the previous one, introducing new concepts gradually. All phases are preserved in Git branches for easy comparison and learning.

## 🚀 Current Status: Phase 4 Complete

### Phase 4: JWT Authentication

**Branch**: `phase4-jwt-authentication`

Implemented stateless JWT authentication with:
- ✅ JWT token generation and validation
- ✅ Custom authentication filter
- ✅ REST API login endpoint
- ✅ Role-based access control with JWT
- ✅ Stateless session management
- ✅ Comprehensive testing guide

**Key Files**:
- `JwtTokenProvider.java` - Token generation and validation
- `JwtAuthenticationFilter.java` - Request interception and authentication
- `AuthController.java` - Login endpoint
- `SecurityConfig.java` - JWT security configuration

## 📖 Documentation

### Phase-Specific Guides

1. **Phase 2**: `PHASE2-DEFAULT-SECURITY.md`
   - Default Spring Security setup
   - Auto-generated passwords
   - Basic authentication

2. **Phase 3**: `PHASE3-CUSTOM-SECURITY.md`
   - Custom form-based authentication
   - In-memory user configuration
   - BCrypt password encoding
   - Role-based access control (RBAC)

3. **Phase 4**: Complete JWT Implementation
   - `PHASE4-JWT-STEP1-DEPENDENCIES.md` - JWT dependencies explained
   - `PHASE4-JWT-STEP2-TOKEN-PROVIDER.md` - Token generation deep dive
   - `PHASE4-JWT-STEP3-AUTHENTICATION-FILTER.md` - Filter implementation
   - `PHASE4-JWT-STEP5-TESTING-GUIDE.md` - Comprehensive testing guide
   - `PHASE4-JWT-COMPLETE.md` - Complete Phase 4 summary

### Additional Resources

- `PHASE3-DEEP-DIVE.md` - Spring Security architecture and best practices
- `INTERVIEW-GUIDE-REQUEST-FLOW.md` - Request flow explanations for interviews
- `GIT-BRANCHING-GUIDE.md` - How to use Git branches for learning
- `GIT-TAGS-VS-BRANCHES.md` - Understanding Git workflow

## 🏗️ Project Structure

```
Spring-Security/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── security/
│       │           ├── config/
│       │           │   └── SecurityConfig.java
│       │           ├── controller/
│       │           │   ├── AdminController.java
│       │           │   ├── AuthController.java
│       │           │   ├── UserController.java
│       │           │   └── WelcomeController.java
│       │           ├── dto/
│       │           │   ├── JwtResponse.java
│       │           │   └── LoginRequest.java
│       │           ├── security/
│       │           │   ├── JwtAuthenticationFilter.java
│       │           │   └── JwtTokenProvider.java
│       │           └── SpringSecurityLearningApplication.java
│       └── resources/
│           └── application.properties
├── pom.xml
└── Documentation files...
```

## 🔧 Technologies Used

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security 6.x**
- **JJWT 0.12.3** (JWT library)
- **Maven** (build tool)
- **BCrypt** (password encoding)

## 🚦 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)
- Postman or curl (for API testing)

### Installation

1. **Clone the repository**:
```bash
git clone <repository-url>
cd Spring-Security
```

2. **Checkout desired phase**:
```bash
# For Phase 4 (JWT Authentication)
git checkout phase4-jwt-authentication

# For Phase 3 (Form-Based Authentication)
git checkout phase3-form-based-auth

# For main branch (latest stable)
git checkout main
```

3. **Build the project**:
```bash
mvn clean install
```

4. **Run the application**:
```bash
mvn spring-boot:run
```

Application will start on: `http://localhost:8080`

## 🧪 Testing Phase 4 (JWT Authentication)

### 1. Login to Get JWT Token

**Request**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin"
}
```

### 2. Access Protected Endpoint

**Request**:
```bash
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response**:
```
Admin Dashboard - Welcome admin! You have ADMIN role access.
```

### Default Users

| Username | Password | Roles |
|----------|----------|-------|
| admin | admin123 | ADMIN, USER |
| user | user123 | USER |
| guest | guest123 | GUEST |

### Available Endpoints

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/welcome` | GET | Public | Welcome message |
| `/api/auth/login` | POST | Public | Login and get JWT |
| `/api/user/profile` | GET | USER, ADMIN | User profile |
| `/api/admin/dashboard` | GET | ADMIN | Admin dashboard |

## 📊 Phase Comparison

### Phase 3 vs Phase 4

| Feature | Phase 3 (Form-Based) | Phase 4 (JWT) |
|---------|---------------------|---------------|
| Authentication | Form login page | REST API endpoint |
| Session | Stateful (server stores) | Stateless (client stores) |
| Token Storage | Server memory | Client (header) |
| CSRF Protection | Enabled | Disabled |
| Mobile Support | Limited | Excellent |
| Scalability | Moderate | High |
| Use Case | Traditional web apps | REST APIs, SPAs |

## 🎓 Key Concepts Learned

### Phase 4 Concepts

1. **JWT Structure**: Header, Payload, Signature
2. **Stateless Authentication**: No server-side session storage
3. **Token-Based Auth**: Client stores and sends token
4. **Custom Filters**: Intercepting requests for authentication
5. **SecurityContext**: Thread-local authentication storage
6. **Token Expiration**: Time-based token validity
7. **Role-Based Authorization**: Access control with JWT

### Security Best Practices

- ✅ BCrypt password encoding
- ✅ Strong JWT secret keys
- ✅ Token expiration (1 hour)
- ✅ HTTPS in production
- ✅ Input validation
- ✅ Error handling
- ✅ Logging authentication events

## 🔍 Git Workflow

### Branches

- `main` - Latest stable version
- `phase3-form-based-auth` - Form-based authentication (frozen)
- `phase4-jwt-authentication` - JWT authentication (current)

### Viewing Different Implementations

```bash
# Compare Phase 3 and Phase 4
git diff phase3-form-based-auth phase4-jwt-authentication

# View Phase 3 code
git checkout phase3-form-based-auth

# Return to Phase 4
git checkout phase4-jwt-authentication
```

### Tags

- `v1.0-phase3` - Phase 3 complete
- `v2.0-phase4` - Phase 4 complete (upcoming)

## 📝 Interview Preparation

This project covers common Spring Security interview topics:

1. **Authentication vs Authorization**
2. **JWT vs Session-based authentication**
3. **Spring Security Filter Chain**
4. **BCrypt password encoding**
5. **Role-Based Access Control (RBAC)**
6. **Stateless vs Stateful authentication**
7. **CSRF protection**
8. **SecurityContext and SecurityContextHolder**

See `INTERVIEW-GUIDE-REQUEST-FLOW.md` for detailed explanations and scenarios.

## 🚀 Next Steps (Future Phases)

### Phase 5 Ideas

- [ ] Refresh token implementation
- [ ] JWT token blacklisting (logout)
- [ ] OAuth2 integration (Google, GitHub)
- [ ] Rate limiting
- [ ] Audit logging
- [ ] Multi-factor authentication (MFA)
- [ ] API documentation with Swagger
- [ ] Database integration (JPA)

## 🤝 Contributing

This is a learning project. Feel free to:
- Fork and experiment
- Add new phases
- Improve documentation
- Share your learnings

## 📄 License

This project is for educational purposes.

## 👨‍💻 Author

Created as a comprehensive Spring Security learning resource.

## 📚 Additional Resources

### Official Documentation
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [JJWT Documentation](https://github.com/jwtk/jjwt)

### Tools
- [JWT.io](https://jwt.io) - JWT debugger
- [Postman](https://www.postman.com/) - API testing
- [Spring Initializr](https://start.spring.io/) - Project generator

### Learning Resources
- Spring Security in Action (Book)
- Baeldung Spring Security Tutorials
- Spring Security Official Guides

## 🎉 Achievements

- ✅ Phase 1: Basic Spring Boot setup
- ✅ Phase 2: Default Spring Security
- ✅ Phase 3: Custom form-based authentication
- ✅ Phase 4: JWT authentication
- 🔄 Phase 5: Coming soon...

---

**Last Updated**: 2026-05-29  
**Current Phase**: Phase 4 - JWT Authentication Complete  
**Status**: ✅ Ready for Production Learning

---

## Quick Start Commands

```bash
# Clone and setup
git clone <repo-url>
cd Spring-Security

# Build
mvn clean install

# Run
mvn spring-boot:run

# Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Access protected endpoint (replace TOKEN)
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer TOKEN"
```

Happy Learning! 🚀