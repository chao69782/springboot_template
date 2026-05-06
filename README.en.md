# SpringBoot Template

A modern permission management system scaffold based on Spring Boot 3.5 + JDK 21.

## 📖 Project Introduction

SpringBoot Template is a backend scaffold for a modern permission management system with separated frontend and backend, developed based on Spring Boot 3.5.9 and JDK 21. It integrates complete user, role, and menu permission management functions, supporting enterprise-level features such as JWT authentication, RSA encrypted login, WeChat Mini Program login, request rate limiting, operation logs, and data permissions.

## 🛠 Tech Stack

| Category | Technology | Version | Description |
| --- | --- |---------| --- |
| **Core Framework** | Spring Boot | 3.5.9   | Basic application framework |
| **Development Environment** | JDK | 21      | Java Development Kit |
| **Persistence Layer** | MyBatis-Plus | 3.5.12  | ORM framework enhancement tool |
| **Database Connection Pool** | Druid | 1.2.24  | Alibaba database connection pool |
| **Database** | MySQL | 8.0+    | Relational database |
| **Cache** | Redis | 6.0+    | In-memory data storage |
| **Security Framework** | Spring Security | 6.x     | Security authentication and authorization |
| **Token Authentication** | Java-JWT | 4.4.0   | JWT generation and parsing |
| **API Documentation** | Knife4j (OpenAPI 3) | 4.4.0   | Enhanced Swagger UI |
| **Utility Library** | Hutool | 5.8.22  | Java utility package |
| **JSON Processing** | FastJSON2 | 2.0.61  | High-performance JSON library |
| **Object Mapping** | dozer | 5.5.1   | Java Bean mapping tool |
| **Excel Processing** | EasyExcel | 3.1.1   | Excel import and export |
| **Captcha** | EasyCaptcha | 1.6.2   | Graphic captcha |
| **Code Simplification** | Lombok | 1.18.38 | Eliminates boilerplate code |

## ✨ Key Features

### 🛡️ Authentication & Authorization
- **Multi-method Login**: Supports account/password login (RSA encrypted transmission), WeChat Mini Program Code login.
- **JWT Authentication**: Stateless authentication, supporting automatic Token refreshing and expiration handling.
- **RBAC Permissions**: Role-Based Access Control, supporting menu-level and button-level permissions.
- **Data Permissions**: Data range control based on MyBatis-Plus plugins (DataScope).

### ⚙️ System Management
- **User Management**: User CRUD, status control, role assignment.
- **Role Management**: Role creation, permission assignment (menus/buttons).
- **Menu Management**: Dynamic routing configuration, tree-structured menus.
- **Department Management**: (Can be added if relevant code exists, currently structure mainly involves Role/User/Menu)
- **Operation Logs**: Global operation log recording based on AOP (`@Log` annotation).

### 🔧 Infrastructure
- **API Documentation**: Integrated Knife4j, providing online interface documentation debugging (`/doc.html`).
- **Parameter Validation**: Integrated JSR-303 (Hibernate Validator), supporting unified parameter validation.
- **Exception Handling**: Global exception capture (`GlobalExceptionHandler`), unified response format (`ApiRest`).
- **File Service**: Supports file upload and download functions.
- **Rate Limiting Protection**: Custom annotation rate limiting based on Redis (`@RequestLimit`).
- **Captcha**: Graphic captcha generation and verification.

## 📂 Project Structure

```
com.chao
├── ability              # Common capability components
│   ├── anno            # Custom annotations (Log, RequestLimit)
│   ├── aspect          # AOP aspects (LogAspect, RequestLimitAspect)
│   ├── encrypt         # Encryption service (RSA)
│   ├── jwt             # JWT utility class
│   ├── mybatis         # MyBatis extensions (DataScope, AutoFill)
│   └── redis           # Redis service encapsulation
├── api                 # Unified API definitions
│   ├── controller      # Base controller
│   ├── dto             # Common DTOs
│   ├── enums           # Common enums
│   └── exception       # Global exception handling
├── config              # Global configuration (Security, Cors, Json, Mybatis, WebMvc)
├── modules             # Business modules
│   ├── captcha         # Graphic captcha module
│   ├── sys             # System core module
│   │   ├── log         # Operation logs
│   │   ├── menu        # Menu management
│   │   ├── role        # Role management
│   │   ├── user        # User management
│   ├── third           # Third-party services (WeChat login)
│   └── upload          # File upload module
├── security            # Spring Security security configuration
│   ├── domain          # UserDetails implementation
│   ├── filter          # JWT filter
│   └── service         # UserDetailsService implementation
└── utils               # General utility classes (Http, BeanMapper, StringUtils...)
```

## 🚀 Quick Start

### 1. Environment Preparation
- **JDK**: 21 or higher
- **Maven**: 3.8+
- **MySQL**: 8.0+
- **Redis**: 6.0+

### 2. Database Configuration
1. Create a database named `demo` (default name, can be modified).
2. Import the `src/main/resources/sql/demo.sql` script to initialize the table structure and data.
3. Modify the database connection information in `src/main/resources/application-dev.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/demo?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 3. Start the Project
Run the `com.chao.DemoApplication` main class to start the project.

### 4. Access API Documentation
After starting successfully, access the Knife4j documentation address:
http://localhost:9527/doc.html
