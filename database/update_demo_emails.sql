-- =====================================================================
-- update_demo_emails.sql   (OPTIONAL helper - not one of the 3 core scripts)
--
-- Replaces the placeholder demo emails with YOUR real Google accounts so
-- you can actually sign in.  Emails are lower-cased automatically because
-- the database stores them in lower case.
--
-- Usage (psql variables, note the quoting):
--   psql -U erp_user -d academic_erp \
--        -v admin_email='your.admin@gmail.com' \
--        -v faculty_email='your.faculty@gmail.com' \
--        -f update_demo_emails.sql
--
-- The ADMIN account and the faculty (USER) account MUST be two different
-- Google accounts (project requirement: separate emails per role).
-- =====================================================================

BEGIN;

UPDATE employees SET email = lower(:'admin_email')
 WHERE email = 'admin.demo@example.com';
UPDATE app_users SET email = lower(:'admin_email')
 WHERE email = 'admin.demo@example.com';

UPDATE employees SET email = lower(:'faculty_email')
 WHERE email = 'faculty1.demo@example.com';
UPDATE app_users SET email = lower(:'faculty_email')
 WHERE email = 'faculty1.demo@example.com';

COMMIT;

-- Check the result:
SELECT u.email, u.role, e.first_name || ' ' || e.last_name AS employee
  FROM app_users u LEFT JOIN employees e ON e.email = u.email
 ORDER BY u.user_id;
