# Spring Security Learning Project 🔐

A step-by-step guide to learning Spring Boot Security from scratch.

## 📋 Project Overview

This project is designed to help you understand Spring Security concepts by implementing them incrementally. We start with a basic Spring Boot application and gradually add security features.

## 🚀 Current Status: Phase 3 - Custom Security Configuration ✅

### What We Have Now:
- ✅ Basic Spring Boot application structure
- ✅ Simple REST API endpoints
- ✅ **Custom Security Configuration**
- ✅ **Three users with different roles (admin, user, guest)**
- ✅ **Role-based access control (RBAC)**
- ✅ **BCrypt password encoding**
- ✅ **Method-level security with @PreAuthorize**

### 📖 Learning Resources:

#### 🏗️ Architecture & Implementation
👉 **[Phase 3 Deep Dive](PHASE3-DEEP-DIVE.md)** - Complete guide covering:
- ✅ Correct implementation sequence
- ✅ Spring Security architecture and request flow
- ✅ Detailed explanation of each component
- ✅ Common mistakes and how to avoid them
- ✅ Best practices and patterns

#### 🎤 Interview Preparation
👉 **[Interview Guide - Request Flow](INTERVIEW-GUIDE-REQUEST-FLOW.md)** - Perfect for interviews:
- ✅ Step-by-step request flow with code examples
- ✅ 4 real-world scenarios explained in detail
- ✅ 7 common interview questions with answers
- ✅ Visual diagrams and flow charts
- ✅ Key points to remember

### Available Endpoints:

#### Public (No Authentication)
```
GET /api/welcome  ✅ Anyone can access
```

#### Authenticated (Login Required)
```
GET /api/info     🔒 Any authenticated user
GET /api/health   🔒 Any authenticated user
```

#### User Endpoints (USER or ADMIN role)
```
GET /api/user/profile    🔒 Any authenticated user
GET /api/user/dashboard  🔒 USER or ADMIN role
GET /api/user/settings   🔒 USER or ADMIN role
GET /api/user/whoami     🔒 Any authenticated user
```

#### Admin Endpoints (ADMIN role only)
```
GET /api/admin/dashboard  🔐 ADMIN role only
GET /api/admin/users      🔐 ADMIN role only
GET /api/admin/settings   🔐 ADMIN role only
```

### Available Users:

| Username | Password | Role | Access Level |
|----------|----------|------|--------------|
| `admin` | `admin123` | ADMIN | Full access |
| `user` | `user123` | USER | User endpoints |
| `guest` | `guest123` | GUEST | Limited access |

📖 **See [PHASE3-CUSTOM-SECURITY.md](PHASE3-CUSTOM-SECURITY.md) for detailed explanation!**

## 🛠️ Prerequisites

- Java 17 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 📦 How to Run

1. **Clone or navigate to the project directory**
   ```bash
   cd Spring-Security
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Test the endpoints**
   
   Open your browser and navigate to:
   ```
   http://localhost:8080/api/welcome  (No login required)
   http://localhost:8080/api/user/profile  (Login required)
   ```
   
   Login with any of these users:
   - **Admin:** username: `admin`, password: `admin123`
   - **User:** username: `user`, password: `user123`
   - **Guest:** username: `guest`, password: `guest123`

## 📚 Learning Path

### Phase 1: Basic Setup ✅
- Basic Spring Boot application
- Simple REST controllers
- No security

### Phase 2: Default Spring Security ✅
- ✅ Added Spring Security dependency
- ✅ All endpoints secured automatically
- ✅ Default login page
- ✅ Auto-generated password
- 📖 [Read Phase 2 Documentation](PHASE2-DEFAULT-SECURITY.md)

### Phase 3: Custom Security Configuration ✅ (Current)
- ✅ Custom SecurityFilterChain
- ✅ In-memory authentication with custom users
- ✅ BCrypt password encoding
- ✅ Role-based access control (RBAC)
- ✅ Method-level security (@PreAuthorize)
- ✅ Multiple user roles (ADMIN, USER, GUEST)
- 📖 [Read Phase 3 Documentation](PHASE3-CUSTOM-SECURITY.md)

### Phase 3: Custom Security Configuration (Coming Soon)
- Custom security configuration
- In-memory authentication
- Custom user details

### Phase 4: Form-Based Authentication (Coming Soon)
- Custom login page
- Logout functionality
- Session management

### Phase 5: Advanced Topics (Coming Soon)
- JWT authentication
- Role-based access control
- Method-level security
- Database authentication

## 📝 Project Structure

```
Spring-Security/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── security/
│   │   │           ├── SpringSecurityLearningApplication.java
│   │   │           └── controller/
│   │   │               └── WelcomeController.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── banner.txt
├── pom.xml
└── README.md
```

## 🎯 Next Steps

To move to Phase 2, we will:
1. Add Spring Security dependency to pom.xml
2. Observe the default security behavior
3. Learn about auto-configuration

## 💡 Tips

- Take it one step at a time
- Test after each change
- Understand the concepts before moving forward
- Check the console logs for important information

## 📖 Resources

- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/index.html)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)

---

**Happy Learning! 🎓**