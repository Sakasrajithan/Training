-- Optional: Hibernate creates all tables automatically (ddl-auto=update).
-- Demo users and sample members/workouts are inserted by DataInitializer on first run.
CREATE DATABASE IF NOT EXISTS fitness_db;
USE fitness_db;

CREATE TABLE IF NOT EXISTS app_users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS members (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email     VARCHAR(255) NOT NULL UNIQUE,
    age       INT,
    height_cm DOUBLE,
    weight_kg DOUBLE,
    goal      VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS workouts (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id        BIGINT NOT NULL,
    name             VARCHAR(255) NOT NULL,
    type             VARCHAR(255) NOT NULL,
    duration_minutes INT,
    calories_burned  INT,
    workout_date     DATE,
    notes            VARCHAR(255)
);
