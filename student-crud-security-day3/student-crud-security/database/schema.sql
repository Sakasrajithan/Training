-- Optional: Hibernate creates these tables automatically (ddl-auto=update).
-- Demo login accounts (admin / user) are created by DataInitializer on first run,
-- so you do NOT need to insert users manually.
CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;

CREATE TABLE IF NOT EXISTS students (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name  VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    course     VARCHAR(255) NOT NULL,
    age        INT
);

CREATE TABLE IF NOT EXISTS app_users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(255) NOT NULL
);

-- Sample students
INSERT INTO students (first_name, last_name, email, course, age) VALUES
('Arun', 'Kumar', 'arun@example.com', 'Computer Science', 20),
('Priya', 'Sharma', 'priya@example.com', 'Electronics', 21);
