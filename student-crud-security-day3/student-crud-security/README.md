# Student CRUD with Spring Security

A Student management REST API secured with **Spring Security (HTTP Basic + role-based access)**.
Built with **Java 17, Spring Boot 3, Spring Data JPA, MySQL** and tested with **Postman**.

## Features
- Full CRUD for students (first name, last name, email, course, age)
- Filter students by course (`?course=Computer Science`)
- Spring Security with users stored in MySQL (BCrypt-hashed passwords)
- Role-based authorization:
  | Role  | GET | POST / PUT / DELETE |
  |-------|-----|---------------------|
  | ADMIN | yes | yes |
  | USER  | yes | no (403 Forbidden) |
- Bean validation + JSON error responses (400, 404, 409)

## Demo accounts (created automatically on first run)
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| user  | user123  | USER  |

## Project structure
```
student-crud-security/
├── pom.xml
├── database/schema.sql
├── postman/Student-CRUD-Security.postman_collection.json
└── src/main/java/com/example/student/
    ├── StudentApplication.java
    ├── model/        Student, AppUser
    ├── repository/   StudentRepository, AppUserRepository
    ├── service/      StudentService
    ├── controller/   StudentController
    ├── security/     SecurityConfig, CustomUserDetailsService, DataInitializer
    └── exception/    ResourceNotFoundException, GlobalExceptionHandler
```

## Prerequisites
JDK 17+, Maven 3.8+, MySQL 8 (localhost:3306), Postman.

## Run
1. Edit `src/main/resources/application.properties` -> set your MySQL username/password.
2. `mvn spring-boot:run`
3. Database `student_db`, tables and the two demo users are created automatically.

## Test with Postman
1. Import `postman/Student-CRUD-Security.postman_collection.json`.
2. The collection sends Basic Auth as **admin** by default.
3. Run folder 1 (ADMIN), then folder 2 (USER gets 403 on write), then folder 3 (401 / 400 / 409 checks).

## Endpoints
| Method | URL | Access |
|--------|-----|--------|
| GET    | /api/students | ADMIN, USER |
| GET    | /api/students/{id} | ADMIN, USER |
| POST   | /api/students | ADMIN |
| PUT    | /api/students/{id} | ADMIN |
| DELETE | /api/students/{id} | ADMIN |

### Sample request body
```json
{
  "firstName": "Kavin",
  "lastName": "Raj",
  "email": "kavin@example.com",
  "course": "Computer Science",
  "age": 20
}
```

### curl example
```
curl -u admin:admin123 http://localhost:8080/api/students
```

## How security works (quick explanation)
1. `SecurityConfig` defines which role can call which HTTP method and enables HTTP Basic auth.
2. `CustomUserDetailsService` loads the user from the `app_users` table.
3. `BCryptPasswordEncoder` checks the password against the stored hash.
4. Wrong/missing credentials -> **401**; correct login but wrong role -> **403**.

## Ideas to extend
- Add a register endpoint, JWT authentication, pagination/sorting, Swagger UI.
