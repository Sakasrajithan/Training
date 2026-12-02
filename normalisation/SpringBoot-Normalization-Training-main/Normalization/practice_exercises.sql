-- ============================================================================
-- Normalization Practical Exercises (3NF & BCNF Anomaly Walkthrough)
-- Added in customized training repository (self-contained sandbox).
--
-- Purpose:
--   1. Demonstrate why unnormalized tables suffer from update & insertion
--      anomalies.
--   2. Practice querying 3NF and BCNF normalized schemas with JOINs and
--      GROUP BY aggregations.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS Normalization_Practice_DB;
USE Normalization_Practice_DB;

DROP TABLE IF EXISTS Practice_Student_Instructor;
DROP TABLE IF EXISTS Practice_Instructor_Course;
DROP TABLE IF EXISTS Practice_Employee;
DROP TABLE IF EXISTS Practice_Department;
DROP TABLE IF EXISTS Employee_Before_3NF;

-- ----------------------------------------------------------------------------
-- Exercise 1: Observing an Update Anomaly Before 3NF
-- ----------------------------------------------------------------------------
CREATE TABLE Employee_Before_3NF (
    Emp_ID INT PRIMARY KEY,
    Emp_Name VARCHAR(50) NOT NULL,
    Dept_ID VARCHAR(10) NOT NULL,
    Dept_Name VARCHAR(50) NOT NULL
);

INSERT INTO Employee_Before_3NF (Emp_ID, Emp_Name, Dept_ID, Dept_Name) VALUES
(101, 'Ravi', 'D1', 'IT'),
(102, 'Kumar', 'D2', 'HR'),
(103, 'Arun', 'D1', 'IT');

-- Suppose D1 is renamed from 'IT' to 'Information Technology', but only one row
-- is updated by mistake:
UPDATE Employee_Before_3NF
SET Dept_Name = 'Information Technology'
WHERE Emp_ID = 101;

-- Inconsistent state: D1 now has two different Dept_Name values!
SELECT Emp_ID, Emp_Name, Dept_ID, Dept_Name
FROM Employee_Before_3NF
ORDER BY Emp_ID;

-- Now solve the same scenario using 3NF tables:
CREATE TABLE Practice_Department (
    Dept_ID VARCHAR(10) PRIMARY KEY,
    Dept_Name VARCHAR(50) NOT NULL
);

CREATE TABLE Practice_Employee (
    Emp_ID INT PRIMARY KEY,
    Emp_Name VARCHAR(50) NOT NULL,
    Dept_ID VARCHAR(10) NOT NULL,
    CONSTRAINT fk_practice_emp_dept
        FOREIGN KEY (Dept_ID) REFERENCES Practice_Department(Dept_ID)
);

INSERT INTO Practice_Department (Dept_ID, Dept_Name) VALUES
('D1', 'IT'),
('D2', 'HR'),
('D3', 'Sales');

INSERT INTO Practice_Employee (Emp_ID, Emp_Name, Dept_ID) VALUES
(101, 'Ravi', 'D1'),
(102, 'Kumar', 'D2'),
(103, 'Arun', 'D1'),
(104, 'Oviya', 'D3');

-- Updating Dept_Name in one place keeps all employees in D1 consistent:
UPDATE Practice_Department
SET Dept_Name = 'Information Technology'
WHERE Dept_ID = 'D1';

SELECT
    D.Dept_ID,
    D.Dept_Name,
    COUNT(E.Emp_ID) AS Employee_Count
FROM Practice_Department AS D
LEFT JOIN Practice_Employee AS E
    ON D.Dept_ID = E.Dept_ID
GROUP BY D.Dept_ID, D.Dept_Name
ORDER BY D.Dept_ID;

-- ----------------------------------------------------------------------------
-- Exercise 2: Preventing Insertion Anomalies with BCNF
-- ----------------------------------------------------------------------------
CREATE TABLE Practice_Instructor_Course (
    Instructor VARCHAR(50) PRIMARY KEY,
    Course VARCHAR(50) NOT NULL
);

CREATE TABLE Practice_Student_Instructor (
    Student VARCHAR(50) NOT NULL,
    Instructor VARCHAR(50) NOT NULL,
    PRIMARY KEY (Student, Instructor),
    CONSTRAINT fk_practice_si_instructor
        FOREIGN KEY (Instructor) REFERENCES Practice_Instructor_Course(Instructor)
);

-- Can add a new instructor/course before any student enrolls!
INSERT INTO Practice_Instructor_Course (Instructor, Course) VALUES
('Kumar', 'Java'),
('Priya', 'Python'),
('Arun', 'DBMS'),
('Meena', 'Spring Boot');

INSERT INTO Practice_Student_Instructor (Student, Instructor) VALUES
('Ravi', 'Kumar'),
('Arun', 'Priya'),
('Ravi', 'Priya'),
('Kumar', 'Arun');

-- Show enrollment counts per instructor and course (including 0-enrollment courses)
SELECT
    I.Instructor,
    I.Course,
    COUNT(S.Student) AS Enrolled_Students
FROM Practice_Instructor_Course AS I
LEFT JOIN Practice_Student_Instructor AS S
    ON I.Instructor = S.Instructor
GROUP BY I.Instructor, I.Course
ORDER BY I.Instructor;
