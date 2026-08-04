# 📚 Course API

A RESTful API for course management built with Java 21 and Spring Boot 3. The project demonstrates modern backend development practices, including JWT authentication, role-based authorization, validation, and a clean layered architecture.

[![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-green?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue?style=flat-square&logo=postgresql)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

---

## ✨ Features

- Secure authentication with JWT
- Role-based authorization
- User, Category and Course management
- Input validation with Jakarta Bean Validation
- RESTful API design
- Interactive API documentation with Swagger
- Unit and integration testing

---

## 🛠️ Technologies

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.5.x |
| Spring Security | 6.x |
| JWT (Auth0) | 4.x |
| PostgreSQL | 15+ |
| Maven | 4.x |
| Hibernate / JPA | - |
| JUnit 5 | - |

---

## 🏗️ Architecture

The project follows a **layered architecture**:

```
Request → Controller → Service → Repository → Entity
                ↓
            Validation
                ↓
          Exception Handling
                ↓
             Response (DTO)
```
---

## 📌 Business Rules

- Course names must be unique.
- Only users with the TEACHER role can be assigned to courses.
- Categories cannot be deleted while associated with existing courses.
- JWT authentication is required for protected endpoints.

---

## 🚀 Getting Started

```bash
git clone ...
cd ...
docker compose up -d
mvn spring-boot:run
```
## 📖 API Documentation

**Swagger UI:** `http://localhost:8080/swagger-ui.html`

**OpenAPI Schema:** `http://localhost:8080/v3/api-docs`

---

## 📡 Main Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/auth/login` | Authenticate user | Public |
| POST | `/users` | Create user | ADMIN |
| GET | `/users` | List users | ADMIN |
| PUT | `/users/{id}` | Update user | ADMIN |
| DELETE | `/users/{id}` | Delete user | ADMIN |
| POST | `/categories` | Create category | TEACHER, ADMIN |
| GET | `/categories` | List categories | Public |
| PUT | `/categories/{id}` | Update category | TEACHER, ADMIN |
| DELETE | `/categories/{id}` | Delete category | TEACHER, ADMIN |
| POST | `/courses` | Create course | TEACHER, ADMIN |
| GET | `/courses` | List courses | Public |
| GET | `/courses/{id}` | Get course | Public |
| PUT | `/courses/{id}` | Update course | TEACHER, ADMIN |
| DELETE | `/courses/{id}` | Delete course | TEACHER, ADMIN |

---

## 📁 Project Structure

```
course-api/
├── src/main/java/br/com/usatec/course_api/
│   ├── config/                  # Configuration & global handlers
│   ├── modules/
│   │   ├── auth/               # Authentication
│   │   ├── user/               # User CRUD
│   │   ├── category/           # Category CRUD
│   │   └── course/             # Course CRUD
│   ├── security/               # JWT & security components
│   ├── exceptions/             # Custom exceptions
│   └── startup/                # Application startup
├── src/main/resources/
│   ├── application.properties
│   └── application-test.properties
├── src/test/                   # Unit & integration tests
├── pom.xml
├── docker-compose.yml
└── README.md
```

---

## 👨‍💻 Author

Jovino Neto

- GitHub: https://github.com/jovinoneto
- LinkedIn: https://linkedin.com/in/jovinoneto
---

**License:** MIT | **Status:** ✅ Production Ready
