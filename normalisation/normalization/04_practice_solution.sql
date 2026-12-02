-- ===========================================================
-- SOLUTION (run after 03_practice_question.sql)
-- ===========================================================

-- a) Candidate keys
--    (student_id, course_id)      -> determines everything
--    (student_id, instructor_id)  -> instructor_id gives course_id
--
-- b) 2NF (partial dependencies on a part of the key):
--      student_id -> student_name
--      course_id  -> course_title
--    3NF (transitive):
--      (student_id, course_id) -> instructor_id -> instructor_name
--
-- c) BCNF violation:
--      instructor_id -> course_id, but instructor_id is NOT a superkey.
--
-- d) BCNF schema
PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS instructor;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;

CREATE TABLE student (
    student_id   INT PRIMARY KEY,
    student_name VARCHAR(50) NOT NULL
);

CREATE TABLE course (
    course_id    VARCHAR(10) PRIMARY KEY,
    course_title VARCHAR(80) NOT NULL
);

CREATE TABLE instructor (
    instructor_id   INT PRIMARY KEY,
    instructor_name VARCHAR(50) NOT NULL,
    course_id       VARCHAR(10) NOT NULL,
    FOREIGN KEY (course_id) REFERENCES course(course_id)
);

CREATE TABLE enrollment (
    student_id    INT,
    instructor_id INT,
    grade         CHAR(2),
    PRIMARY KEY (student_id, instructor_id),
    FOREIGN KEY (student_id)    REFERENCES student(student_id),
    FOREIGN KEY (instructor_id) REFERENCES instructor(instructor_id)
);

-- e) Migrate data (parents first)
INSERT INTO student    SELECT DISTINCT student_id, student_name FROM enrollment_raw;
INSERT INTO course     SELECT DISTINCT course_id, course_title  FROM enrollment_raw;
INSERT INTO instructor SELECT DISTINCT instructor_id, instructor_name, course_id FROM enrollment_raw;
INSERT INTO enrollment SELECT student_id, instructor_id, grade FROM enrollment_raw;

-- f) Rebuild the original view
SELECT s.student_name, c.course_title, i.instructor_name, e.grade
FROM enrollment e
JOIN student    s ON s.student_id    = e.student_id
JOIN instructor i ON i.instructor_id = e.instructor_id
JOIN course     c ON c.course_id     = i.course_id
ORDER BY s.student_name, c.course_title;

-- g) Students per instructor
SELECT i.instructor_name, COUNT(e.student_id) AS num_students
FROM instructor i
LEFT JOIN enrollment e ON e.instructor_id = i.instructor_id
GROUP BY i.instructor_id, i.instructor_name
ORDER BY num_students DESC;
