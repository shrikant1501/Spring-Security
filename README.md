# Spring Security Learning Project 🔐

A step-by-step guide to learning Spring Boot Security from scratch.

## 📋 Project Overview

This project is designed to help you understand Spring Security concepts by implementing them incrementally. We start with a basic Spring Boot application and gradually add security features.

## 🚀 Current Status: Phase 2 - Default Spring Security ✅

### What We Have Now:
- ✅ Basic Spring Boot application structure
- ✅ Simple REST API endpoints
- ✅ **Spring Security dependency added**
- ✅ **All endpoints are now secured with default configuration**
- ✅ **Auto-generated password on startup**

### Available Endpoints (Now Secured):

```
GET http://localhost:8080/api/welcome  (requires authentication)
GET http://localhost:8080/api/info     (requires authentication)
GET http://localhost:8080/api/health   (requires authentication)
```

### How to Access:
1. Start the application
2. Look for the generated password in console logs:
   ```
   Using generated security password: <your-password-here>
   ```
3. Navigate to any endpoint - you'll be redirected to `/login`
4. Login with:
   - **Username:** `user`
   - **Password:** (from console)

📖 **See [PHASE2-DEFAULT-SECURITY.md](PHASE2-DEFAULT-SECURITY.md) for detailed explanation!**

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

4. **Find the generated password**
   
   Look in the console output for:
   ```
   Using generated security password: 8e557245-73e2-4286-969a-ff57fe326d75
   ```

5. **Test the endpoints**
   
   Open your browser and navigate to:
   ```
   http://localhost:8080/api/welcome
   ```
   
   You'll be redirected to the login page. Use:
   - Username: `user`
   - Password: (from step 4)

## 📚 Learning Path

### Phase 1: Basic Setup ✅
- Basic Spring Boot application
- Simple REST controllers
- No security

### Phase 2: Default Spring Security ✅ (Current)
- ✅ Added Spring Security dependency
- ✅ All endpoints secured automatically
- ✅ Default login page
- ✅ Auto-generated password
- 📖 [Read Phase 2 Documentation](PHASE2-DEFAULT-SECURITY.md)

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