-- =====================================================================
-- insert_academic_erp.sql
-- Academic ERP - Use Case 2.4 "Course TA Registration"
--
-- Step 3 of 3 (run AFTER create_ and alter_).
--
-- *** DEVELOPMENT / DEMO DATA ONLY - not real people. ***
-- Every email ends in @example.com (staff) or @demo.erp.local (students)
-- so demo rows are easy to recognise and delete.
--
-- IMPORTANT - GOOGLE LOGIN:
-- Real Google sign-in needs real Google accounts.  The three staff emails
-- below are placeholders.  After running this script, replace two of them
-- with your OWN Google accounts using update_demo_emails.sql
-- (see README.md, section "Make the demo emails log-in-able").
--
--   admin.demo@example.com     -> role ADMIN  (use account #1 of yours)
--   faculty1.demo@example.com  -> role USER   (use account #2 of yours)
--   faculty2.demo@example.com  -> role USER   (leave as is: a second
--                                 faculty used to test "not your course")
--
-- Run (psql):
--   psql -U erp_user -d academic_erp -f insert_academic_erp.sql
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- Departments
-- ---------------------------------------------------------------------
INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Administration',  20),
    (2, 'Computer Science', 60),
    (3, 'Electronics',      60);

-- ---------------------------------------------------------------------
-- Domains (programmes a student can belong to)
-- ---------------------------------------------------------------------
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
    (1, 'M.Tech CSE',  2025, 40, 'B.E./B.Tech in CS, IT or a related branch'),
    (2, 'M.Tech ECE',  2025, 40, 'B.E./B.Tech in Electronics or a related branch'),
    (3, 'iM.Tech CSE', 2025, 30, 'Higher secondary with Mathematics');

-- ---------------------------------------------------------------------
-- Employees (demo).  Two are faculty, one is administrative staff.
-- ---------------------------------------------------------------------
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department_id) VALUES
    (1, 'Ravi',  'Menon', 'faculty1.demo@example.com', 'Professor',           NULL, 2),
    (2, 'Sunita','Rao',   'faculty2.demo@example.com', 'Associate Professor',  NULL, 3),
    (3, 'Demo',  'Admin', 'admin.demo@example.com',    'Administrative Officer', NULL, 1);

-- ---------------------------------------------------------------------
-- Courses (demo).  Course 7 is deliberately taught by nobody.
-- ---------------------------------------------------------------------
INSERT INTO courses (course_id, course_code, name, description, year, term, credits, capacity) VALUES
    (1, 'CS101', 'Data Structures',               'Lists, trees, graphs and hashing.',          2025, 'Autumn', 4, 60),
    (2, 'CS201', 'Database Management Systems',   'Relational model, SQL, normalisation.',      2025, 'Autumn', 4, 50),
    (3, 'CS301', 'Enterprise Software Development','Layered architecture, REST, security.',     2025, 'Spring', 4, 45),
    (4, 'EC101', 'Digital Logic Design',          'Combinational and sequential circuits.',     2025, 'Autumn', 3, 60),
    (5, 'EC201', 'Analog Circuits',               'Amplifiers, feedback and op-amp circuits.',  2025, 'Spring', 4, 40),
    (6, 'EC301', 'Embedded Systems',              'Microcontrollers and real-time software.',   2025, 'Spring', 3, 35),
    (7, 'GE101', 'Technical Communication',       'Unassigned demo course (no faculty).',       2025, 'Autumn', 2, 80);

-- ---------------------------------------------------------------------
-- Faculty_Courses: who teaches what
--   Faculty 1 (Ravi Menon)  -> CS101, CS201, CS301
--   Faculty 2 (Sunita Rao)  -> EC101, EC201, EC301
-- ---------------------------------------------------------------------
INSERT INTO faculty_courses (faculty_id, course_id) VALUES
    (1, 1), (1, 2), (1, 3),
    (2, 4), (2, 5), (2, 6);

-- ---------------------------------------------------------------------
-- Students (demo) - 12 students over 3 domains
-- ---------------------------------------------------------------------
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain_id) VALUES
    ( 1, 'MT2025001',  'Aarav',  'Nair',      'aarav.nair@demo.erp.local',      NULL, 8.70, 12, 2027, 1),
    ( 2, 'MT2025002',  'Diya',   'Sharma',    'diya.sharma@demo.erp.local',     NULL, 9.10, 12, 2027, 1),
    ( 3, 'MT2025003',  'Karthik','Reddy',     'karthik.reddy@demo.erp.local',   NULL, 8.25, 12, 2027, 1),
    ( 4, 'MT2025004',  'Ishita', 'Banerjee',  'ishita.banerjee@demo.erp.local', NULL, 8.95, 12, 2027, 1),
    ( 5, 'MT2025101',  'Rohan',  'Mehta',     'rohan.mehta@demo.erp.local',     NULL, 8.40, 12, 2027, 2),
    ( 6, 'MT2025102',  'Ananya', 'Pillai',    'ananya.pillai@demo.erp.local',   NULL, 9.30, 12, 2027, 2),
    ( 7, 'MT2025103',  'Vikram', 'Singh',     'vikram.singh@demo.erp.local',    NULL, 7.90, 12, 2027, 2),
    ( 8, 'MT2025104',  'Sneha',  'Kulkarni',  'sneha.kulkarni@demo.erp.local',  NULL, 8.60, 12, 2027, 2),
    ( 9, 'IMT2025001', 'Arjun',  'Das',       'arjun.das@demo.erp.local',       NULL, 8.10,  8, 2030, 3),
    (10, 'IMT2025002', 'Meera',  'Joshi',     'meera.joshi@demo.erp.local',     NULL, 9.00,  8, 2030, 3),
    (11, 'IMT2025003', 'Farhan', 'Ali',       'farhan.ali@demo.erp.local',      NULL, 8.30,  8, 2030, 3),
    (12, 'IMT2025004', 'Neha',   'Gupta',     'neha.gupta@demo.erp.local',      NULL, 8.80,  8, 2030, 3);

-- ---------------------------------------------------------------------
-- Course_TA: two allocations that already exist, so you can immediately
-- try registering a DUPLICATE (student 2 for CS101 -> expect HTTP 409).
-- ---------------------------------------------------------------------
INSERT INTO course_ta (course_id, student_id) VALUES
    (1, 2),   -- Diya Sharma  is TA for CS101 (Faculty 1's course)
    (4, 6);   -- Ananya Pillai is TA for EC101 (Faculty 2's course)

-- ---------------------------------------------------------------------
-- app_users: Google email -> application role
-- ---------------------------------------------------------------------
INSERT INTO app_users (email, role) VALUES
    ('admin.demo@example.com',    'ADMIN'),
    ('faculty1.demo@example.com', 'USER'),
    ('faculty2.demo@example.com', 'USER');

-- ---------------------------------------------------------------------
-- We inserted explicit ids above, so move each identity counter past the
-- highest id; otherwise the next INSERT by the application would try id 1
-- again and fail.
-- ---------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('departments',     'department_id'), (SELECT MAX(department_id) FROM departments));
SELECT setval(pg_get_serial_sequence('domains',         'domain_id'),     (SELECT MAX(domain_id)     FROM domains));
SELECT setval(pg_get_serial_sequence('employees',       'employee_id'),   (SELECT MAX(employee_id)   FROM employees));
SELECT setval(pg_get_serial_sequence('students',        'student_id'),    (SELECT MAX(student_id)    FROM students));
SELECT setval(pg_get_serial_sequence('courses',         'course_id'),     (SELECT MAX(course_id)     FROM courses));
SELECT setval(pg_get_serial_sequence('faculty_courses', 'id'),            (SELECT MAX(id)            FROM faculty_courses));
SELECT setval(pg_get_serial_sequence('course_ta',       'id'),            (SELECT MAX(id)            FROM course_ta));
SELECT setval(pg_get_serial_sequence('app_users',       'user_id'),       (SELECT MAX(user_id)       FROM app_users));

COMMIT;
