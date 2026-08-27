# Inventory Authentication API

Backend application developed for the Backend Developer Machine Test.

The application provides user registration, JWT based authentication, role based authorization, country restriction during registration, product management and API documentation.

---

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security
- JWT (JSON Web Token)
- Spring Data JPA / Hibernate
- H2 Database
- PostgreSQL
- BCrypt
- Swagger / OpenAPI
- Maven
- JUnit 5 / MockMvc

---

## Features

### Authentication

- User registration
- User login using JWT
- Password encryption using BCrypt
- JWT expiration
- JWT validation
- Logout with JWT token blocklisting
- Protected API endpoints

---

### Authorization

The application supports two roles:

```text
ROLE_USER
ROLE_ADMIN
```

---