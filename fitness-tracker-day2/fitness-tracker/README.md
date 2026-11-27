# Fitness Tracker API

A small REST API to log workouts, built with **Java 17, Spring Boot 3, Spring Data JPA, MySQL**, and tested with **Postman**.

## Features
- CRUD for workouts (name, type, duration, calories, date, notes)
- Filter workouts by type (`?type=CARDIO`)
- Summary endpoint (total workouts, minutes, calories)
- Input validation and JSON error messages

## Project structure
```
fitness-tracker/
├── pom.xml
├── database/schema.sql                  (optional manual DB script + sample data)
├── postman/Fitness-Tracker.postman_collection.json
└── src/main/java/com/example/fitness/
    ├── FitnessTrackerApplication.java
    ├── model/Workout.java
    ├── repository/WorkoutRepository.java
    ├── service/WorkoutService.java
    ├── controller/WorkoutController.java
    └── exception/ (ResourceNotFoundException, GlobalExceptionHandler)
```

## Prerequisites
- JDK 17+
- Maven 3.8+
- MySQL 8 running on localhost:3306
- Postman

## Setup & run
1. Open `src/main/resources/application.properties` and set your MySQL `username` and `password`.
2. The database `fitness_db` and the `workouts` table are created automatically on first run.
3. Start the app:
   ```
   mvn spring-boot:run
   ```
4. API runs at `http://localhost:8080`.

## Test with Postman
1. Postman -> **Import** -> select `postman/Fitness-Tracker.postman_collection.json`.
2. Run the requests in order (Create -> Get all -> Update -> Summary -> Delete).

## Endpoints
| Method | URL | Description |
|--------|-----|-------------|
| POST   | /api/workouts | Create a workout |
| GET    | /api/workouts | List all (optional `?type=CARDIO`) |
| GET    | /api/workouts/{id} | Get one |
| PUT    | /api/workouts/{id} | Update |
| DELETE | /api/workouts/{id} | Delete |
| GET    | /api/workouts/summary | Totals |

### Sample request body
```json
{
  "name": "Morning Run",
  "type": "CARDIO",
  "durationMinutes": 30,
  "caloriesBurned": 300,
  "workoutDate": "2026-11-27",
  "notes": "5 km around the park"
}
```

## Ideas to extend
- Add a `User` entity and link workouts to users
- Add pagination and date-range filters
- Add Spring Security + JWT
