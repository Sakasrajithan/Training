# Boyce-Codd Normal Form (BCNF)

## Definition
A relation is in BCNF if, for **every** non-trivial functional dependency X -> Y, **X is a superkey**.

BCNF is stricter than 3NF: 3NF allows X -> A when A is a prime attribute, BCNF does not.

## Example (3NF but not BCNF)

`Enrollment(student, course, instructor)`

Rules:
- Each instructor teaches only one course: `instructor -> course`
- A student takes a course with one instructor: `(student, course) -> instructor`

Candidate keys: `(student, course)` and `(student, instructor)`
Prime attributes: student, course, instructor (all of them).

| student | course | instructor |
|---------|--------|------------|
| Kiran | DBMS | Dr. Rao |
| Divya | DBMS | Dr. Rao |
| Kiran | Networks | Dr. Iyer |
| Divya | DBMS | Dr. Sen |

- **3NF?** Yes. In `instructor -> course`, `course` is prime, so 3NF allows it.
- **BCNF?** No. `instructor` is not a superkey.

Anomaly: if Dr. Iyer's only student leaves, we lose the fact that Dr. Iyer teaches Networks. Changing an instructor's course requires editing many rows.

## Decomposition into BCNF

Split on the violating FD `instructor -> course`:

- `InstructorCourse(instructor PK, course)`
- `StudentInstructor(student, instructor)` with PK `(student, instructor)`

The decomposition is lossless (the shared attribute `instructor` is a key in `InstructorCourse`).
Trade-off: the FD `(student, course) -> instructor` is no longer enforced by a single table. BCNF can lose dependency preservation, which is why 3NF is sometimes preferred in practice.

## SQL

```sql
CREATE TABLE InstructorCourse (
    instructor VARCHAR(50) PRIMARY KEY,
    course     VARCHAR(50) NOT NULL
);

CREATE TABLE StudentInstructor (
    student    VARCHAR(50),
    instructor VARCHAR(50),
    PRIMARY KEY (student, instructor),
    FOREIGN KEY (instructor) REFERENCES InstructorCourse(instructor)
);

INSERT INTO InstructorCourse VALUES
 ('Dr. Rao','DBMS'), ('Dr. Iyer','Networks'), ('Dr. Sen','DBMS');

INSERT INTO StudentInstructor VALUES
 ('Kiran','Dr. Rao'), ('Divya','Dr. Rao'),
 ('Kiran','Dr. Iyer'), ('Divya','Dr. Sen');

-- Reconstruct the original table
SELECT si.student, ic.course, si.instructor
FROM StudentInstructor si
JOIN InstructorCourse ic ON si.instructor = ic.instructor;
```

## 3NF vs BCNF summary

| | 3NF | BCNF |
|---|-----|------|
| Condition on X -> A | X superkey OR A prime | X must be superkey |
| Removes redundancy | Mostly | More fully |
| Dependency preserving | Always achievable | Not always |
| Lossless | Yes | Yes |
