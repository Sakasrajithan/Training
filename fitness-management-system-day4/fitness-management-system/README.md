# Fitness Management System

One combined weekly project: **fitness tracking + CRUD + Spring Security + MySQL + Postman**.

| Day | Task | Where it lives in this project |
|-----|------|--------------------------------|
| 1 | Fitness tracker (Spring Boot + MySQL + Postman) | Workouts CRUD, summaries, MySQL, Postman collection |
| 2 | Student CRUD with Spring Security | Members CRUD (the "student" record is now a fitness member) with Spring Security roles |
| 3 | Combined weekly project | Workouts are linked to members, per-member summary, register endpoint, H2 quick-run profile |

**Tech:** Java 17, Spring Boot 3.2, Spring Security (HTTP Basic + roles), Spring Data JPA, MySQL 8 (H2 optional), Postman.

## Features
- **Members CRUD** - name, email (unique), age, height, weight, fitness goal
- **Workouts CRUD** - each workout belongs to a member (name, type, duration, calories, date, notes)
- Filters: `/api/members?goal=...`, `/api/workouts?memberId=1&type=CARDIO`
- **Summaries:** overall and per member (total workouts, minutes, calories)
- **Spring Security:** users in DB, BCrypt passwords, role-based access, public register endpoint
- Validation + clean JSON errors (400 / 401 / 403 / 404 / 409)

## Roles
| Action | ADMIN | USER |
|--------|:----:|:----:|
| View members / workouts | yes | yes |
| Add / edit workouts | yes | yes |
| Delete workouts | yes | no (403) |
| Add / edit / delete members | yes | no (403) |

Demo accounts (auto-created): `admin / admin123` (ADMIN), `user / user123` (USER).
New accounts from `POST /api/auth/register` get the USER role.

## Prerequisites
JDK 17+, Maven 3.8+, Postman. MySQL 8 is needed only for the default profile.

## Run option A - with MySQL (default)
1. Edit `src/main/resources/application.properties` and set your MySQL username/password.
2. `mvn spring-boot:run`
3. The `fitness_db` database, tables, demo users and sample data are created automatically.

## Run option B - instantly, no MySQL (H2 in-memory)
```
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
Data resets on every restart. Good for a quick demo.

When you see `>>> Demo accounts ready` in the console, the API is live at **http://localhost:8080**.

Quick check:
```
curl -u admin:admin123 http://localhost:8080/api/members
```

## Test with Postman
1. Import `postman/Fitness-Management-System.postman_collection.json`.
2. The collection uses Basic Auth as **admin** by default (variable `baseUrl` = http://localhost:8080).
3. Run the folders in order: Auth -> Members -> Workouts -> USER role checks -> Security & validation checks.

## Endpoints
| Method | URL | Access |
|--------|-----|--------|
| POST | /api/auth/register | public |
| GET | /api/members , /api/members/{id} , /api/members/{id}/summary | ADMIN, USER |
| POST / PUT / DELETE | /api/members , /api/members/{id} | ADMIN |
| GET | /api/workouts , /api/workouts/{id} , /api/workouts/summary | ADMIN, USER |
| POST / PUT | /api/workouts , /api/workouts/{id} | ADMIN, USER |
| DELETE | /api/workouts/{id} | ADMIN |

### Sample bodies
Member:
```json
{ "fullName": "Kavin Raj", "email": "kavin@example.com", "age": 22,
  "heightCm": 172.0, "weightKg": 70.0, "goal": "MUSCLE_GAIN" }
```
Workout:
```json
{ "memberId": 1, "name": "Evening Cycling", "type": "CARDIO",
  "durationMinutes": 60, "caloriesBurned": 500, "workoutDate": "2026-11-27", "notes": "Hill route" }
```

## Project structure
```
fitness-management-system/
├── pom.xml
├── database/schema.sql
├── postman/Fitness-Management-System.postman_collection.json
└── src/main
    ├── resources/ application.properties, application-h2.properties
    └── java/com/example/fitness/
        ├── FitnessApplication.java
        ├── model/        Member, Workout, AppUser
        ├── dto/          RegisterRequest
        ├── repository/   MemberRepository, WorkoutRepository, AppUserRepository
        ├── service/      MemberService, WorkoutService
        ├── controller/   MemberController, WorkoutController, AuthController
        ├── security/     SecurityConfig, CustomUserDetailsService, DataInitializer
        └── exception/    ResourceNotFoundException, DuplicateResourceException, GlobalExceptionHandler
```

## How security works
1. `SecurityConfig` maps each URL + HTTP method to a role and enables HTTP Basic auth.
2. `CustomUserDetailsService` loads the account from `app_users`.
3. `BCryptPasswordEncoder` verifies the password against the stored hash.
4. Missing/wrong credentials -> **401**; right login but wrong role -> **403**.

## Troubleshooting
- `Access denied for user 'root'` -> fix username/password in `application.properties`.
- Port 8080 busy -> change `server.port`.
- No MySQL installed -> use run option B (H2).
