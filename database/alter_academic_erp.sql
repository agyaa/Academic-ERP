-- =====================================================================
-- alter_academic_erp.sql
-- Academic ERP - Use Case 2.4 "Course TA Registration"
--
-- Step 2 of 3 (run AFTER create_academic_erp.sql, BEFORE insert_...).
-- Adds the integrity rules to the tables: UNIQUE constraints, CHECK
-- constraints, FOREIGN KEYS (referential integrity) and indexes.
--
-- Run (psql):
--   psql -U erp_user -d academic_erp -f alter_academic_erp.sql
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. UNIQUE constraints
-- ---------------------------------------------------------------------
ALTER TABLE employees ADD CONSTRAINT uq_employees_email     UNIQUE (email);
ALTER TABLE students  ADD CONSTRAINT uq_students_email      UNIQUE (email);
ALTER TABLE students  ADD CONSTRAINT uq_students_roll       UNIQUE (roll_number);
ALTER TABLE courses   ADD CONSTRAINT uq_courses_code        UNIQUE (course_code);
ALTER TABLE app_users ADD CONSTRAINT uq_app_users_email     UNIQUE (email);

-- A faculty member can be linked to the same course only once.
ALTER TABLE faculty_courses
    ADD CONSTRAINT uq_faculty_courses UNIQUE (faculty_id, course_id);

-- DUPLICATE TA PREVENTION: the same student cannot be TA for the same
-- course twice.  The service layer checks first (to give a friendly
-- message); this constraint is the final safety net, even if two
-- requests arrive at the same instant.
ALTER TABLE course_ta
    ADD CONSTRAINT uq_course_ta_course_student UNIQUE (course_id, student_id);

-- ---------------------------------------------------------------------
-- 2. CHECK constraints
-- ---------------------------------------------------------------------
-- Emails are stored in lower case, so the plain UNIQUE constraints above
-- are effectively case-insensitive (Google emails are case-insensitive).
ALTER TABLE employees ADD CONSTRAINT ck_employees_email_lower CHECK (email = lower(email));
ALTER TABLE students  ADD CONSTRAINT ck_students_email_lower  CHECK (email = lower(email));
ALTER TABLE app_users ADD CONSTRAINT ck_app_users_email_lower CHECK (email = lower(email));

-- Only the two roles required by the project deliverables.
ALTER TABLE app_users ADD CONSTRAINT ck_app_users_role CHECK (role IN ('ADMIN', 'USER'));

ALTER TABLE departments ADD CONSTRAINT ck_departments_capacity CHECK (capacity >= 0);
ALTER TABLE domains     ADD CONSTRAINT ck_domains_capacity     CHECK (capacity >= 0);
ALTER TABLE courses     ADD CONSTRAINT ck_courses_capacity     CHECK (capacity >= 0);
ALTER TABLE courses     ADD CONSTRAINT ck_courses_credits      CHECK (credits > 0);
ALTER TABLE students    ADD CONSTRAINT ck_students_cgpa
    CHECK (cgpa IS NULL OR (cgpa >= 0 AND cgpa <= 10));

-- ---------------------------------------------------------------------
-- 3. FOREIGN KEYS (referential integrity)
-- ---------------------------------------------------------------------
-- Employee -> Department, Student -> Domain:
-- RESTRICT (the default) = you cannot delete a department/domain that
-- still has employees/students, which protects real data.
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
    FOREIGN KEY (department_id) REFERENCES departments (department_id);

ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
    FOREIGN KEY (domain_id) REFERENCES domains (domain_id);

-- Link tables: a link row has no meaning without its parents, so when a
-- course / faculty / student is deleted, its link rows are deleted too.
ALTER TABLE faculty_courses
    ADD CONSTRAINT fk_faculty_courses_faculty
    FOREIGN KEY (faculty_id) REFERENCES employees (employee_id) ON DELETE CASCADE;

ALTER TABLE faculty_courses
    ADD CONSTRAINT fk_faculty_courses_course
    FOREIGN KEY (course_id) REFERENCES courses (course_id) ON DELETE CASCADE;

ALTER TABLE course_ta
    ADD CONSTRAINT fk_course_ta_course
    FOREIGN KEY (course_id) REFERENCES courses (course_id) ON DELETE CASCADE;

ALTER TABLE course_ta
    ADD CONSTRAINT fk_course_ta_student
    FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE CASCADE;

-- ---------------------------------------------------------------------
-- 4. INDEXES on foreign-key columns that are searched often.
-- (The UNIQUE constraints above already create indexes for
--  faculty_courses.faculty_id and course_ta.course_id, because those are
--  the first column of the composite unique key.)
-- ---------------------------------------------------------------------
CREATE INDEX ix_employees_department  ON employees (department_id);
CREATE INDEX ix_students_domain       ON students (domain_id);
CREATE INDEX ix_faculty_courses_course ON faculty_courses (course_id);
CREATE INDEX ix_course_ta_student     ON course_ta (student_id);
