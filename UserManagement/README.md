# User Management System – Spring Boot REST API

## 📌 Project Overview

User Management System is a RESTful Backend Application built using Java and Spring Boot. It focuses on secure user authentication, authorization, and role-based access control (RBAC).
The system allows users to register and authenticate securely, while administrators can manage users and assign roles based on their permissions.
The application uses Spring Security and JWT (JSON Web Token) to protect endpoints and ensure that only authorized users can access restricted resources.

## 🚀 Technologies Used

- **Java 17+**
- **Spring Boot**
- **Spring Security**
- **Spring Data JPA**
- **Hibernate**
- **Spring Validation**
- **JWT (JSON Web Token)**
- **BCrypt Password Encoder**
- **PostgreSQL / Relational Database**
- **Maven**

## ✨ Features

### 1. Authentication & Authorization

- User Registration.
- User Login.
- JWT-based Authentication.
- Access Token Generation and Validation.
- Refresh Token Mechanism.
- Refresh Token Rotation.
- Secure Logout with Token Revocation.
- Stateless Authentication.
- Password Hashing using BCrypt.
- Role-Based Access Control (RBAC).
- Method-Level Security using `@PreAuthorize`.

### 2. User Management

- Create new users.
- Retrieve all users with pagination.
- Retrieve a user by ID.
- Update user information.
- Delete users.
- Assign roles to users.
- Update existing user roles.

### 3. Security Features

- Secure password storage using BCrypt.
- JWT Authentication Filter.
- Custom UserDetailsService.
- Custom UserDetails implementation.
- Stateless session management.
- Protected API endpoints.
- Role-based endpoint authorization.
- Login Rate Limiting.
- Refresh Token Hashing using SHA-256.
- Refresh Token Expiration and Revocation.

### 4. Additional Features

- Pagination and sorting for user records.
- Input validation using Jakarta Validation.
- Centralized exception handling.
- Many-to-Many relationship between users and roles.

## 🏗️ Project Architecture

The project follows a layered architecture to separate responsibilities and improve maintainability.

```text
UserManagement/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ahmed/UserManagement/
│   │   │       │
│   │   │       ├── configuration/
│   │   │       │
│   │   │       ├── controller/
│   │   │       │
│   │   │       ├── customDetails/
│   │   │       │
│   │   │       ├── dto/
│   │   │       │
│   │   │       ├── entities/
│   │   │       │
│   │   │       ├── enums/
│   │   │       │
│   │   │       ├── exceptions/
│   │   │       │
│   │   │       ├── filter/
│   │   │       │
│   │   │       ├── initialization/
│   │   │       │
│   │   │       ├── repositories/
│   │   │       │
│   │   │       ├── services/
│   │   │       │
│   │   │       └── UserManagementApplication.java
│   │   │
│   │   └── resources/
│   │
│   └── test/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

### Architecture Layers

| Layer         | Responsibility                                       |
| ------------- | ---------------------------------------------------- |
| Controller    | Handles HTTP requests and responses.                 |
| Service       | Contains business logic.                             |
| Repository    | Handles database operations using Spring Data JPA.   |
| Entity        | Represents database tables.                          |
| DTO           | Transfers data between client and server.            |
| Configuration | Configures Spring Security and application settings. |
| Filter        | Handles JWT authentication for incoming requests.    |
| CustomDetails | Provides custom user authentication details.         |
| Exceptions    | Handles application errors.                          |

## 🔐 Authentication Flow

The application uses JWT-based stateless authentication.

### Login Process

1. The client sends username and password to the login endpoint.
2. Spring Security authenticates the user through `AuthenticationManager`.
3. The password is verified using BCrypt.
4. An Access Token is generated after successful authentication.
5. A Refresh Token is generated and stored securely in the database as a SHA-256 hash.
6. Both tokens are returned to the client.

### Accessing Protected Endpoints

1. The client sends the Access Token in the Authorization header.
2. `JwtAuthenticationFilter` intercepts the request.
3. The JWT is validated.
4. User details and authorities are loaded.
5. Spring Security authorizes the request based on the user's roles.

### Token Management

- Access Token expiration: 15 minutes.
- Refresh Token expiration: 7 days.
- Refresh Token rotation.
- Refresh Token revocation during logout.
- Refresh Tokens are stored as SHA-256 hashes rather than plain text.

Example Authorization Header:

```http
Authorization: Bearer YOUR_ACCESS_TOKEN
```

## 👥 Roles & Permissions

The system uses Role-Based Access Control (RBAC).
| Role | Permissions |
| ------------ | ------------------------------------------------- |
| ROLE_ADMIN | Full user management and role management. |
| ROLE_MANAGER | View all users and retrieve user details. |
| ROLE_USER | Default role assigned during public registration. |

### Authorization Matrix

| API               | ADMIN | MANAGER | USER |
| ----------------- | :---: | :-----: | :--: |
| Get All Users     |  ✅   |   ✅    |  ❌  |
| Get User By ID    |  ✅   |   ✅    |  ❌  |
| Create User       |  ✅   |   ❌    |  ❌  |
| Update User       |  ✅   |   ❌    |  ❌  |
| Delete User       |  ✅   |   ❌    |  ❌  |
| Update User Roles |  ✅   |   ❌    |  ❌  |

Authorization is implemented using Spring Security annotations such as:

```java
@PreAuthorize("hasRole('ADMIN')")
```

```java
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
```

## 🌐 API Endpoints

Base URL:

```text
http://localhost:8080
```

### Authentication APIs

| Method | Endpoint             | Description          | Access |
| ------ | -------------------- | -------------------- | ------ |
| POST   | `/api/auth/register` | Register a new user  | Public |
| POST   | `/api/auth/login`    | Authenticate a user  | Public |
| POST   | `/api/auth/refresh`  | Refresh access token | Public |
| POST   | `/api/auth/logout`   | Revoke refresh token | Public |

### User Management APIs

| Method | Endpoint                              | Description                        | Access         |
| ------ | ------------------------------------- | ---------------------------------- | -------------- |
| GET    | `/api/users/getAllUsers`              | Retrieve all users with pagination | ADMIN, MANAGER |
| GET    | `/api/users/getUserById/{id}`         | Retrieve user by ID                | ADMIN, MANAGER |
| POST   | `/api/users/createUser`               | Create a new user                  | ADMIN          |
| PUT    | `/api/users/updateUserData/{id}`      | Update user information            | ADMIN          |
| DELETE | `/api/users/deleteById/{id}`          | Delete a user                      | ADMIN          |
| PUT    | `/api/users/updateUserRoles/{userId}` | Update user roles                  | ADMIN          |

### Pagination Example

```http
GET /api/users/getAllUsers?page=0&size=10&sort=id,asc
```

## 🗄️ Database Design

The application uses Spring Data JPA and Hibernate for database persistence.

### Main Entities

#### 1. AppUser

Stores user information:

- id
- userName
- email
- password
- fullName
- enabled
- createdAt
- updatedAt

#### 2. Role

Stores available system roles:

- id
- name

#### 3. User_Roles

Represents the Many-to-Many relationship between users and roles:

- id
- user_id
- role_id

#### 4. RefreshToken

Stores refresh token information:

- id
- tokenHash
- user_id
- expiredAt
- createdAt
- revokedAt
- replacedByTokenHash

### Entity Relationships

- One user can have multiple roles.
- One role can be assigned to multiple users.
- One user can have multiple refresh tokens.

## ⚙️ Installation & Setup

### Prerequisites

Make sure you have installed:

- Java 17 or later.
- Maven.
- A supported relational database.
- Postman (for API testing).
- Git.

### 1. Clone the Repository

```bash
git clone YOUR_REPOSITORY_URL
```

### 2. Navigate to the Project Directory

```bash
cd UserManagement
```

### 3. Configure the Database

Update your `application.properties` file with your database connection settings.
Example configuration for MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user_management
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Make sure the database exists before running the application.

### 4. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or using Maven Wrapper on Windows:

```bash
mvnw.cmd spring-boot:run
```

The application will start at:

```text
http://localhost:8080
```

## 🧪 API Testing

The APIs can be tested using Postman.
Recommended testing scenarios:

1. Register a new user.
2. Login using valid credentials.
3. Login using invalid credentials.
4. Access a protected endpoint without a JWT.
5. Access an ADMIN endpoint using a MANAGER token.
6. Access an ADMIN endpoint using an ADMIN token.
7. Retrieve users with pagination.
8. Create, update, and delete users as ADMIN.
9. Update user roles as ADMIN.
10. Refresh an expired Access Token using a valid Refresh Token.
11. Logout and verify Refresh Token revocation.

## 🔒 Security Considerations

- Passwords are never stored as plain text.
- BCrypt is used for password hashing.
- Access Tokens are validated on protected requests.
- Refresh Tokens are stored using SHA-256 hashing.
- Refresh Tokens have expiration and revocation mechanisms.
- Sensitive endpoints are protected using role-based authorization.
- Login attempts are rate-limited by IP address.

For production deployment, secrets and database credentials should be stored in environment variables or a secure secrets manager.

## 📌 Future Improvements

- Account Management APIs.
- Transaction Management APIs.
- Account ownership validation.
- Transaction approval and rejection workflows.
- Audit Logging for login attempts and role changes.
- Automated testing using JUnit and Mockito.
- Integration testing using Spring Security Test.
- API documentation using Swagger / OpenAPI.

## 👨‍💻 Author

**Ahmed Gamal Gaber**
Java Backend Developer

---

## 📄 License

This project is developed for educational and backend development purposes.
