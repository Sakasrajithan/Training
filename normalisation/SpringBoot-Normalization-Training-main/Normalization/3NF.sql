-- ============================================================================
-- Third Normal Form (3NF) Training Example
-- Original source: https://github.com/Dharaneesh2612/SpringBoot/tree/main/Normalization
--
-- Concept:
--   A table is in 3NF if it is in 2NF and has no transitive dependencies
--   (non-key attributes must depend ONLY on the primary key, not on another
--   non-key attribute).
--
--   In an unnormalized table:
--     Employee_Combined(Emp_ID, Emp_Name, Dept_ID, Dept_Name)
--   the functional dependencies are:
--     Emp_ID -> Emp_Name, Dept_ID
--     Dept_ID -> Dept_Name   (transitive dependency: Emp_ID -> Dept_ID -> Dept_Name)
--
--   Decomposing into Department and Employee removes the transitive dependency
--   so each department name is stored once and referenced via a foreign key.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS Comdb;
USE Comdb;

-- Drop child table before parent table to allow safe, idempotent re-runs.
DROP TABLE IF EXISTS Employee;
DROP TABLE IF EXISTS Department;

CREATE TABLE Department (
    Dept_ID VARCHAR(10) PRIMARY KEY,
    Dept_Name VARCHAR(50) NOT NULL
);

CREATE TABLE Employee (
    Emp_ID INT PRIMARY KEY,
    Emp_Name VARCHAR(50) NOT NULL,
    Dept_ID VARCHAR(10) NOT NULL,
    CONSTRAINT fk_employee_department
        FOREIGN KEY (Dept_ID) REFERENCES Department(Dept_ID)
);

INSERT INTO Department (Dept_ID, Dept_Name) VALUES
('D1', 'IT'),
('D2', 'HR'),
('D3', 'Sales');

INSERT INTO Employee (Emp_ID, Emp_Name, Dept_ID) VALUES
(101, 'Ravi', 'D1'),
(102, 'Kumar', 'D2'),
(103, 'Arun', 'D1'),
(104, 'Oviya', 'D3');

-- Inspect normalized base tables
SELECT Dept_ID, Dept_Name
FROM Department
ORDER BY Dept_ID;

SELECT Emp_ID, Emp_Name, Dept_ID
FROM Employee
ORDER BY Emp_ID;

-- Lossless join reconstructing the full employee + department view
SELECT
    E.Emp_ID,
    E.Emp_Name,
    D.Dept_ID,
    D.Dept_Name
FROM Employee AS E
INNER JOIN Department AS D
    ON E.Dept_ID = D.Dept_ID
ORDER BY E.Emp_ID;
