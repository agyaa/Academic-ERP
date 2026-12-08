# Academic ERP – Use Case 2.4: Course TA Registration

A faculty member signs in with Google, picks one of **the courses he/she teaches** from a dropdown, selects a
student and registers that student as a Teaching Assistant (TA). An administrator can see all TA allocations.

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Maven, Spring Data JPA/Hibernate, Spring Security (Google OAuth 2.0 / OIDC) |
| Frontend | React 18, Vite, JavaScript, React Router, Axios, plain CSS |
| Database | PostgreSQL (`academic_erp`, user `erp_user`) |

```
academic-erp/
├── backend/    Spring Boot app (port 8080)      -> ~/esd/academic-erp/backend
├── frontend/   React + Vite app (port 5173)     -> ~/esd/academic-erp/frontend
├── database/   create_ / alter_ / insert_ SQL scripts (+ optional update_demo_emails.sql)
└── docs/       DATABASE_DESIGN.md and Database_Design_Academic_ERP.pdf (deliverable #2)
```

> **Honest status note.** The SQL scripts were executed and tested on PostgreSQL 16. The React code was bundled
> successfully and the pages' styling was checked visually. The Spring Boot code was syntax-checked, but it
> **could not be compiled or run** where it was written (no internet access to download Maven dependencies), and
> **Google login has not been tested** (it needs your Google credentials). Run the steps below on your machine; if
> Maven reports a compile error, send me the message and I will fix it.

---

## 1. Prerequisites
Java 17 JDK, Maven 3.9+, Node.js 18+ (npm), PostgreSQL 14+, a Google account for each role (see step 3).

## 2. Database
```bash
cd database
# (once, as the postgres superuser)
#   CREATE USER erp_user WITH PASSWORD 'choose-a-password';
#   CREATE DATABASE academic_erp OWNER erp_user;

psql -U erp_user -d academic_erp -f create_academic_erp.sql
psql -U erp_user -d academic_erp -f alter_academic_erp.sql
psql -U erp_user -d academic_erp -f insert_academic_erp.sql
```
### Make the demo emails log-in-able
The seed data uses placeholder emails (`@example.com`). Replace two of them with **two different real Google accounts**
(the project requires separate accounts for Admin and Normal User):
```bash
psql -U erp_user -d academic_erp \
     -v admin_email='your.admin.account@gmail.com' \
     -v faculty_email='your.faculty.account@gmail.com' \
     -f update_demo_emails.sql
```
`faculty2.demo@example.com` (Sunita Rao) stays as a second faculty who can never log in; she exists to prove that
Faculty 1 cannot touch her courses.

## 3. Google OAuth credentials (you must do this once)
1. Open <https://console.cloud.google.com/> → create/select a project.
2. **APIs & Services → OAuth consent screen**: choose *External*, fill the app name and your email.
   While the app is in *Testing* status, add **both** Google accounts under **Test users**.
3. **APIs & Services → Credentials → Create credentials → OAuth client ID** → type **Web application**.
4. **Authorized redirect URIs** → add exactly:
   `http://localhost:8080/login/oauth2/code/google`
5. Copy the **Client ID** and **Client secret**.

Never commit these values. They are passed as environment variables.

## 4. Run the backend
```bash
cd ~/esd/academic-erp/backend
export DB_PASSWORD='the-erp_user-password'
export GOOGLE_CLIENT_ID='xxxxxxxx.apps.googleusercontent.com'
export GOOGLE_CLIENT_SECRET='xxxxxxxx'
# optional: export FRONTEND_URL='http://localhost:5173'   (this is the default)
mvn spring-boot:run
```
(Windows PowerShell: `$env:DB_PASSWORD='...'`.) The app refuses to start without `DB_PASSWORD`, `GOOGLE_CLIENT_ID`
and `GOOGLE_CLIENT_SECRET`. Hibernate is set to `validate`: it checks the tables exist and match the entities but never
changes the schema.

## 5. Run the frontend
```bash
cd ~/esd/academic-erp/frontend
npm install
npm run dev
```
Open **http://localhost:5173** (use `localhost`, not `127.0.0.1`, so the session cookie is shared with the backend).

## 6. Demo script

### Normal flow
1. Click **Sign in with Google** with the *faculty* account → faculty dashboard.
2. The course dropdown lists only CS101, CS201, CS301.
3. Search/select a student (e.g. *Aarav*), choose a course, click **Register as TA** → green success message, and the
   student appears in "TAs for my courses".
4. Log out, sign in with the *admin* account → administrator dashboard listing all allocations.

### Exception flows
| Test | How | Expected |
|---|---|---|
| Duplicate TA | Register *Diya Sharma* for CS101 (already seeded) | 409 – "already registered as a TA" |
| Unregistered Google account | Sign in with a third Google account | Login page: "not been registered" |
| Admin opens faculty page | Signed in as admin, go to `/faculty` | "Access denied" page; API returns 403 |
| Faculty opens admin page | Signed in as faculty, go to `/admin` | "Access denied" page; API returns 403 |
| Not logged in | Open `/faculty` while logged out | Redirected to login; API returns 401 |
| Course not taught by me | Browser console snippet below, `courseId: 4` (Sunita's EC101) | 403 – "You can only register TAs for courses you teach" |
| Course not found | same snippet, `courseId: 999` | 404 – "Course not found" |
| Student not found | same snippet, `studentId: 999, courseId: 1` | 404 – "Student not found" |
| Missing fields | same snippet with body `{}` | 400 with field errors |
| Faculty profile missing | Add a 3rd Google email to `app_users` with role `USER` but no employee row, sign in | 404 – "No faculty profile exists…" |

Console snippet (run in the browser console while on `http://localhost:5173`, signed in as the faculty):
```js
const csrf = decodeURIComponent(document.cookie.match(/XSRF-TOKEN=([^;]+)/)[1]);
fetch('http://localhost:8080/api/faculty/ta-registrations', {
  method: 'POST', credentials: 'include',
  headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': csrf },
  body: JSON.stringify({ studentId: 1, courseId: 4 })
}).then(async r => console.log(r.status, await r.json()));
```
This bypasses the UI on purpose, to show the rules are enforced by the **server**, not the dropdown.

## 7. REST API
| Method & URL | Role | Description | Success |
|---|---|---|---|
| `GET /api/auth/me` | any logged-in | Current user `{email, name, role}` | 200 |
| `POST /api/auth/logout` | any | Ends the session | 200 |
| `GET /api/faculty/courses` | USER | Courses taught by me | 200 |
| `GET /api/faculty/students?q=` | USER | Students (max 50, optional search) | 200 |
| `GET /api/faculty/ta-registrations` | USER | TA rows for my courses | 200 |
| `POST /api/faculty/ta-registrations` | USER | Body `{studentId, courseId}` | 201 |
| `GET /api/admin/ta-registrations` | ADMIN | All TA rows | 200 |

Error format (always the same): `{timestamp, status, error, message, path, fieldErrors?}`.
Statuses: 400 invalid request · 401 not logged in · 403 not allowed · 404 not found · 409 duplicate · 500 unexpected
(generic message only; details go to the server log).

## 8. Rules and assumptions
Enforced in `TaRegistrationService` (and the database): faculty identified by Google email; course exists; faculty teaches the
course; student exists; no duplicate TA row (also a DB `UNIQUE`). **Assumptions:** one `Course_TA` row represents both "register as TA"
and "allocate to course" (the UML has no separate TA table); the admin dashboard is a read-only view I added so the
Admin role has a purpose. **No other restrictions** (e.g. maximum TAs) are enforced because the specification defines none.

## 9. Troubleshooting
| Symptom | Cause / fix |
|---|---|
| `redirect_uri_mismatch` from Google | The redirect URI in step 3 must be exactly `http://localhost:8080/login/oauth2/code/google` |
| "Access blocked: app not verified" | Add your accounts as *Test users* on the consent screen |
| Backend fails at start: `Could not resolve placeholder` | An environment variable (step 4) is not set in that terminal |
| Backend fails: `Schema-validation` | Run the three SQL scripts first, in order |
| Login works but dashboard bounces to login | Use `localhost` consistently; clear cookies for localhost |
| POST returns 403 "CSRF token" | Reload the page so the `XSRF-TOKEN` cookie is refreshed |
| Login page says "not been registered" | The Google email is not in `app_users` (lower-case) |
