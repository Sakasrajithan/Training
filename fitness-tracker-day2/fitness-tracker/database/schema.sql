-- Optional: Hibernate creates the table automatically (ddl-auto=update).
-- Run this only if you prefer to create things manually in MySQL.
CREATE DATABASE IF NOT EXISTS fitness_db;
USE fitness_db;

CREATE TABLE IF NOT EXISTS workouts (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(255) NOT NULL,
    type             VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    calories_burned  INT NOT NULL,
    workout_date     DATE NOT NULL,
    notes            VARCHAR(255)
);

-- Sample data
INSERT INTO workouts (name, type, duration_minutes, calories_burned, workout_date, notes) VALUES
('Morning Run', 'CARDIO', 30, 300, '2026-11-20', '5 km around the park'),
('Chest Day', 'STRENGTH', 45, 250, '2026-11-21', 'Bench press and push-ups'),
('Sunrise Yoga', 'YOGA', 40, 150, '2026-11-22', 'Flexibility focus');
