-- ===========================================================
-- PRACTICE QUESTION: Normalize to 3NF / BCNF
-- ===========================================================
-- A university stores everything in one table:
--   enrollment_raw(student_id, student_name, course_id, course_title,
--                  instructor_id, instructor_name, grade)
--
-- Business rules:
--   1. student_id    -> student_name
--   2. course_id     -> course_title
--   3. instructor_id -> instructor_name, course_id   (an instructor teaches ONE course)
--   4. (student_id, course_id) -> instructor_id, grade
--
-- TASKS
--   a) Find the candidate keys.
--   b) Identify the partial dependencies (2NF violations) and
--      transitive dependencies (3NF violations).
--   c) Identify the BCNF violation.
--   d) Create the BCNF tables with PKs and FKs.
--   e) Migrate the data from enrollment_raw using INSERT ... SELECT.
--   f) Write a query listing: student_name, course_title,
--      instructor_name, grade (rebuild the original view).
--   g) Write a query: number of students per instructor.
--
-- Write your answers below the data. Solution is in 04_practice_solution.sql.
-- ===========================================================

DROP TABLE IF EXISTS enrollment_raw;

CREATE TABLE enrollment_raw (
    student_id      INT,
    student_name    VARCHAR(50),
    course_id       VARCHAR(10),
    course_title    VARCHAR(80),
    instructor_id   INT,
    instructor_name VARCHAR(50),
    grade           CHAR(2)
);

INSERT INTO enrollment_raw VALUES
 (101,'Kiran','C1','Database Systems',  1,'Dr. Rao', 'A'),
 (102,'Divya','C1','Database Systems',  1,'Dr. Rao', 'B'),
 (101,'Kiran','C2','Computer Networks', 2,'Dr. Iyer','B'),
 (103,'Arun', 'C1','Database Systems',  3,'Dr. Sen', 'A'),
 (102,'Divya','C3','Operating Systems', 4,'Dr. Nair','C'),
 (104,'Meena','C3','Operating Systems', 4,'Dr. Nair','A');

-- YOUR ANSWERS BELOW
