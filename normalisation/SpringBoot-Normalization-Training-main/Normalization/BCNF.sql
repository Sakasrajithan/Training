-- ============================================================================
-- Boyce-Codd Normal Form (BCNF) Training Example
-- Original source: https://github.com/Dharaneesh2612/SpringBoot/tree/main/Normalization
--
-- Concept:
--   A table is in BCNF if for every non-trivial functional dependency X -> Y,
--   X is a superkey.
--
--   Consider a combined enrollment table:
--     Enrollment(Student, Course, Instructor)
--   where:
--     (Student, Course) -> Instructor
--     Instructor -> Course   (each instructor teaches exactly one course)
--
--   Although (Student, Course) and (Student, Instructor) are candidate keys
--   and Course is a prime attribute (so the table can satisfy 3NF), the
--   determinant "Instructor" in Instructor -> Course is NOT a superkey.
--   This causes insertion, update, and deletion anomalies.
--
--   Decomposing into Instructor_Course(Instructor, Course) and
--   Student_Instructor(Student, Instructor) ensures every determinant is a
--   superkey while preserving the relationship via foreign key + join.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS BCNF_DB;
USE BCNF_DB;

-- Drop child table before parent table to allow safe, idempotent re-runs.
DROP TABLE IF EXISTS Student_Instructor;
DROP TABLE IF EXISTS Instructor_Course;

CREATE TABLE Instructor_Course (
    Instructor VARCHAR(50) PRIMARY KEY,
    Course VARCHAR(50) NOT NULL
);

CREATE TABLE Student_Instructor (
    Student VARCHAR(50) NOT NULL,
    Instructor VARCHAR(50) NOT NULL,
    PRIMARY KEY (Student, Instructor),
    CONSTRAINT fk_student_instructor_instructor
        FOREIGN KEY (Instructor) REFERENCES Instructor_Course(Instructor)
);

INSERT INTO Instructor_Course (Instructor, Course) VALUES
('Kumar', 'Java'),
('Priya', 'Python'),
('Arun', 'DBMS');

INSERT INTO Student_Instructor (Student, Instructor) VALUES
('Ravi', 'Kumar'),
('Arun', 'Priya'),
('Ravi', 'Priya'),
('Kumar', 'Arun');

-- Inspect BCNF-decomposed tables
SELECT Instructor, Course
FROM Instructor_Course
ORDER BY Instructor;

SELECT Student, Instructor
FROM Student_Instructor
ORDER BY Student, Instructor;

-- Lossless join reconstructing student enrollments with course names
SELECT
    S.Student,
    S.Instructor,
    I.Course
FROM Student_Instructor AS S
INNER JOIN Instructor_Course AS I
    ON S.Instructor = I.Instructor
ORDER BY S.Student, S.Instructor;
