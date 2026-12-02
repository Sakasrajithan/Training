# Spring Boot Normalization Training

A focused SQL database normalization training repository extracted from the `Normalization` folder of [Dharaneesh2612/SpringBoot](https://github.com/Dharaneesh2612/SpringBoot/tree/main/Normalization) and enhanced with clearer schema constraints, idempotent execution, educational SQL annotations, and hands-on anomaly exercises.

## Training Overview

Although hosted inside a broader Spring Boot training repository, the `Normalization` module focuses specifically on **relational database normalization** using SQL (`3NF` and `BCNF`). It contains standalone SQL scripts (no Java or Spring Boot source files were present in the original `Normalization` folder) that walk through decomposing tables to eliminate data redundancy and anomalies, then reconstructing the full view using `INNER JOIN`.

## Training Objectives

- Understand how **Third Normal Form (3NF)** removes transitive dependencies between non-key attributes.
- Understand how **Boyce-Codd Normal Form (BCNF)** resolves anomalies when a non-superkey determinant exists in a table with overlapping candidate keys.
- Practice defining **primary keys**, **composite primary keys**, **foreign key constraints**, and `NOT NULL` rules.
- Reconstruct normalized relational data cleanly using `INNER JOIN` and `LEFT JOIN` queries.

## Concepts Covered

- **Transitive Dependency & 3NF**: Eliminating `Emp_ID -> Dept_ID -> Dept_Name` by splitting `Employee` and `Department`.
- **Determinant vs. Superkey & BCNF**: Eliminating the non-superkey dependency `Instructor -> Course` in `(Student, Instructor, Course)` by splitting into `Instructor_Course` and `Student_Instructor`.
- **Referential Integrity**: Enforcing valid relationships via named `FOREIGN KEY` constraints (`fk_employee_department`, `fk_student_instructor_instructor`).
- **Update & Insertion Anomalies**: Comparing denormalized vs. normalized designs in practical SQL exercises.
- **Lossless Join Decomposition**: Restoring combined employee/department and student/instructor/course records with `INNER JOIN`.

## Technologies Used

- **SQL (MySQL dialect)**: `CREATE DATABASE`, `USE`, `DROP TABLE`, `CREATE TABLE`, `INSERT`, `UPDATE`, `SELECT`, `INNER JOIN`, `LEFT JOIN`, `GROUP BY`, `ORDER BY`
- **Target RDBMS**: MySQL 8.0+ (or MariaDB; standard DDL/DML queries are also compatible with SQLite when database-selection statements are omitted)
- *Note*: The original `Normalization/` folder contains `.sql` scripts only—no Java, Maven, Gradle, or Spring Boot application code is included or required to run these exercises.

## Project Structure

```text
SpringBoot-Normalization-Training/
├── .gitignore
├── README.md
└── Normalization/
    ├── 3NF.sql                 # Original 3NF example (improved with comments, constraints & idempotency)
    ├── BCNF.sql                # Original BCNF example (improved with comments, constraints & idempotency)
    └── practice_exercises.sql  # Added self-contained anomaly & JOIN/GROUP BY exercises
```

## Explanation of Important Source Files

| File | Origin | Purpose |
| --- | --- | --- |
| `Normalization/3NF.sql` | Original (enhanced) | Creates database `Comdb` with `Department` and `Employee` tables to demonstrate 3NF decomposition, inserts sample records, and joins both tables. |
| `Normalization/BCNF.sql` | Original (enhanced) | Creates database `BCNF_DB` with `Instructor_Course` and `Student_Instructor` tables to demonstrate BCNF decomposition, inserts sample records, and joins both tables. |
| `Normalization/practice_exercises.sql` | Added in customization | Creates a separate `Normalization_Practice_DB` sandbox showing an update anomaly before 3NF, its fix in 3NF, and insertion-anomaly prevention in BCNF with `LEFT JOIN` aggregation. |

## Setup Instructions

1. Install **MySQL Server 8.0+** (or MariaDB) and ensure the `mysql` CLI client or MySQL Workbench is available.
2. Clone this repository:
   ```bash
   git clone https://github.com/abivignesh701/SpringBoot-Normalization-Training.git
   cd SpringBoot-Normalization-Training
   ```
3. Configure your local MySQL credentials via environment variables or a local client config (`~/.my.cnf`) rather than hardcoding passwords in scripts:
   ```bash
   export MYSQL_PWD="your_local_password"
   ```
   *(On PowerShell: `$env:MYSQL_PWD = "your_local_password"`)*

## Execution Instructions

Run each script directly using the `mysql` CLI:

```bash
mysql -u root < Normalization/3NF.sql
mysql -u root < Normalization/BCNF.sql
mysql -u root < Normalization/practice_exercises.sql
```

Or open any `.sql` file in **MySQL Workbench** / **DBeaver** and execute the entire script. All scripts are idempotent and can be re-run safely.

## Database Configuration

Each script creates and selects its own isolated schema:

- `Normalization/3NF.sql` → `Comdb` (`Department`, `Employee`)
- `Normalization/BCNF.sql` → `BCNF_DB` (`Instructor_Course`, `Student_Instructor`)
- `Normalization/practice_exercises.sql` → `Normalization_Practice_DB` (`Employee_Before_3NF`, `Practice_Department`, `Practice_Employee`, `Practice_Instructor_Course`, `Practice_Student_Instructor`)

No `.env` files, database passwords, or credentials are stored in this repository.

## Practical Examples

### 1. Third Normal Form (`Normalization/3NF.sql`)

Reconstructing `Employee` and `Department` with `INNER JOIN`:

```sql
SELECT
    E.Emp_ID,
    E.Emp_Name,
    D.Dept_ID,
    D.Dept_Name
FROM Employee AS E
INNER JOIN Department AS D
    ON E.Dept_ID = D.Dept_ID
ORDER BY E.Emp_ID;
```

**Observed Output:**

| Emp_ID | Emp_Name | Dept_ID | Dept_Name |
| --- | --- | --- | --- |
| 101 | Ravi | D1 | IT |
| 102 | Kumar | D2 | HR |
| 103 | Arun | D1 | IT |
| 104 | Oviya | D3 | Sales |

### 2. Boyce-Codd Normal Form (`Normalization/BCNF.sql`)

Reconstructing `Student`, `Instructor`, and `Course`:

```sql
SELECT
    S.Student,
    S.Instructor,
    I.Course
FROM Student_Instructor AS S
INNER JOIN Instructor_Course AS I
    ON S.Instructor = I.Instructor
ORDER BY S.Student, S.Instructor;
```

**Observed Output:**

| Student | Instructor | Course |
| --- | --- | --- |
| Arun | Priya | Python |
| Kumar | Arun | DBMS |
| Ravi | Kumar | Java |
| Ravi | Priya | Python |

## Changes Made in the Customized Version

### Preserved Original Content
- Extracted the complete `Normalization/` folder (`3NF.sql` and `BCNF.sql`) from `Dharaneesh2612/SpringBoot` (`main` branch), preserving all original database names (`Comdb`, `BCNF_DB`), table names, column names, sample rows, and join queries.

### Enhancements Added
1. **Idempotent Script Execution**: Added `CREATE DATABASE IF NOT EXISTS` and reverse-dependency `DROP TABLE IF EXISTS` statements in `3NF.sql` and `BCNF.sql` so scripts can be re-executed cleanly without manual database cleanup.
2. **Stronger Schema Constraints & Deterministic Ordering**: Added `NOT NULL` column constraints, explicit foreign key constraint names (`fk_employee_department`, `fk_student_instructor_instructor`), and `ORDER BY` clauses on `SELECT` queries.
3. **Inline Educational SQL Documentation**: Added header and inline comments in `3NF.sql` and `BCNF.sql` explaining the functional dependencies, normal-form rules, and anomalies prevented by each decomposition.
4. **Practical Anomaly & Aggregation Exercises**: Added `Normalization/practice_exercises.sql` demonstrating an update anomaly before 3NF, single-row department updates in 3NF, and insertion-anomaly prevention in BCNF using `LEFT JOIN` and `GROUP BY`.
5. **Comprehensive Documentation & Repository Hygiene**: Added this `README.md` and a `.gitignore` excluding local secrets, IDE metadata, and temporary database files.

## Original Source Repository Attribution

- **Original Repository**: [https://github.com/Dharaneesh2612/SpringBoot](https://github.com/Dharaneesh2612/SpringBoot)
- **Original Source Folder**: [Normalization](https://github.com/Dharaneesh2612/SpringBoot/tree/main/Normalization)
- **Original Author**: Dharaneesh J (`Dharaneesh2612`)
- **Source Commit**: `ccbc49a` (`Add normalization SQL examples`, branch `main`)

## License Information

The original repository (`Dharaneesh2612/SpringBoot`) does not include a `LICENSE` file or explicit license declaration. Original training scripts (`Normalization/3NF.sql` and `Normalization/BCNF.sql`) remain attributed to the original author (`Dharaneesh2612`), and no conflicting license is asserted over the original material.
