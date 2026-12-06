# Online Examination System: Web Version

The desktop (Swing) project rebuilt as a web application: **Servlets + JSP + JDBC + MySQL on Apache Tomcat**.
It uses the same `oes_db` database as the desktop version, so accounts, exams and results are shared.

## Run it

1. Make sure MySQL is running (Windows service **MySQL80**).
2. Check `src/db.properties` has your MySQL user and password.
3. Open a Command Prompt in this folder and run:
   ```
   .\run.bat
   ```
4. Open <http://localhost:8080/oes/>. Press `Ctrl+C` in the window to stop.

Logins: `admin / admin123`, `faculty / faculty123`, `student / student123` (if you haven't changed them).

`run.bat` compiles the code, registers the app with Tomcat and starts it. It expects Tomcat in
`%USERPROFILE%\apache-tomcat-10.1.61`, and uses the Java that came with Eclipse unless `JAVA_HOME` is set.

### In Eclipse

*File > Import > General > Existing Projects into Workspace*, and choose this folder. Eclipse compiles into
`WebContent/WEB-INF/classes`, and Tomcat reloads the app when classes change. To start the server from Eclipse
with **Run on Server** instead of `run.bat`, you would need the Eclipse "Web Developer Tools" plugin, which isn't
installed; `run.bat` doesn't need it. Keep it running while you edit.

## How a request flows

```
Browser -> Tomcat -> CommonFilter -> CsrfFilter -> AuthFilter -> Servlet -> Service -> DAO -> MySQL
                                                                    |
                                                                    v
                                                      forward to a JSP, which renders the HTML
```

| Tier | Where | What it does |
|---|---|---|
| Presentation | `WebContent/WEB-INF/views/*.jsp`, `assets/` | Pages only. Java code in JSPs is switched off in `web.xml`. |
| Controller | `src/oes/web/*Servlet.java`, filters, listener | Reads the request, calls a service, picks the page. |
| Business | `src/oes/service/` | Rules: validation, permissions, marking. |
| Data | `src/oes/dao/`, `src/oes/db/` | SQL through PreparedStatements; in-memory demo mode if MySQL is down. |
| Model | `src/oes/model/` | User, Student, Exam, Question, ExamAttempt... |

## Servlets

| URL | Servlet | Who |
|---|---|---|
| `/login`, `/register`, `/logout` | LoginServlet, RegisterServlet, LogoutServlet | everyone |
| `/student/dashboard`, `/student/exams` | StudentDashboardServlet, StudentExamsServlet | students |
| `/student/exam` | TakeExamServlet | students |
| `/student/results` | StudentResultsServlet | students |
| `/faculty/dashboard`, `/faculty/exams`, `/faculty/questions` | FacultyDashboardServlet, FacultyExamsServlet, QuestionBankServlet | faculty |
| `/faculty/courses`, `/faculty/questions/import` | CoursesServlet, QuestionImportServlet | faculty |
| `/reports`, `/reports/export` | ReportsServlet | faculty, admin |
| `/admin/dashboard`, `/admin/classes`, `/admin/students`, `/admin/exams`, `/admin/faculty` | AdminDashboardServlet, AdminClassesServlet, AdminStudentsServlet, AdminExamsServlet, AdminFacultyServlet | admin |
| `/profile`, `/settings`, `/photo` | ProfileServlet, SettingsServlet, PhotoServlet | any logged-in user |

## What changes from desktop to web (good viva answers)

- **Many users at once.** Tomcat runs one servlet object on many threads, so servlets and services keep no
  per-user fields. The desktop's single `SessionManager` would mix users up; each visitor now has an `HttpSession`.
- **Post/Redirect/Get.** After a POST the servlet redirects, so refreshing a page never repeats an action.
- **Filters.** `AuthFilter` is one central login and role check; `CsrfFilter` blocks forged form posts;
  `CommonFilter` handles UTF-8 and security headers. Their order is set in `web.xml`.
- **The server is in charge of the exam.** Questions, answers and the deadline live in the session
  (`ActiveExam`). The browser never receives correct answers, and its countdown can't extend the time.
  An exam is recorded once only, even after a double click or when the time runs out mid-submit.
- **Output escaping.** `${x}` in a JSP doesn't escape HTML, so user text always goes through `<c:out>`, which stops
  script injection (XSS). PreparedStatements stop SQL injection.
- **Sessions.** The session id changes at login (session fixation), the cookie is HttpOnly, and logout is POST-only.
- **`Class.forName` is back.** Tomcat starts `DriverManager` before web apps load, so a driver in `WEB-INF/lib`
  doesn't register itself the way it does in a desktop app. `AppListener` releases it on shutdown.

## Fixed compared with the desktop version

- Scores are out of the marks of the questions asked, so a full score is always 100% (faculty set marks per question).
- Faculty see and manage only their own exams; admins see all.
- Admin has a screen to create faculty accounts.
- Faculty and admin profile edits, and profile pictures, are saved in MySQL.
- Exams with no questions are hidden from students.

## Database

`db/schema.sql` creates everything from scratch and **deletes existing data** when re-run. You don't need it if
`oes_db` already exists: `SchemaUpgrade` adds anything missing at start-up, without deleting data
(this version adds the `user_photos` table).

## Known limits

- Passwords are unsalted SHA-256, kept so the desktop and web versions can share accounts. Use BCrypt or PBKDF2 in production.
- A student can retake an exam; every attempt is kept.
- Login has no limit on repeated attempts, and the app runs over plain HTTP. A public deployment needs both fixed.
- Each database call opens a new connection. A connection pool is the upgrade for heavy traffic.
- Notifications and Appearance settings are placeholders, as in the desktop version.

## Phase III: courses, reports, Excel upload, separate admin

| Who | New pages |
|---|---|
| Faculty | **Course Management** (`/faculty/courses`): subjects taught, per class, with student counts and rosters. **Reports** (`/reports`): exam summaries, score distribution, attempts, class performance, CSV download. **Excel upload** on the Question Bank. |
| Admin | Own **dashboard** (`/admin/dashboard`), **Classes & Courses** (`/admin/classes`), **Students** (`/admin/students`), **All Exams** (`/admin/exams`), **Reports**. Admins oversee; only faculty create exams and write questions. |
| Students | Pick their **class** when registering; it shows on My Profile. |

**Excel format** (one question per row; a heading row is skipped; download `assets/templates/question_template.xlsx`):

| A | B | C | D | E | F | G |
|---|---|---|---|---|---|---|
| Question | Option A | Option B | Option C | Option D | Correct (A-D, 1-4 or the option text) | Marks (optional, default 1) |

Every row is checked before anything is saved; if any row has a problem nothing is imported and the rows are listed.
`.xlsx` is read without extra libraries (it is a ZIP of XML files: `oes.util.SheetReader`), with DOCTYPEs refused (XXE) and size limits.

**Database:** new tables `classes` and `course_assignments`, and `students.class_id`. `SchemaUpgrade` adds them to an existing
`oes_db` with demo data (CSE-A, CSE-B, IT-A; the demo faculty teaches 3 courses; the demo student is in CSE-A).
Reports use SQL aggregates: `COUNT`, `AVG`, `MAX`, `MIN`, `SUM(CASE ...)` with `GROUP BY` (`JdbcReportDAO`).

## Online version (Firebase + Cloud Run)

| Piece | Service | File |
|---|---|---|
| The address (`<project>.web.app`) | Firebase Hosting forwards every request to Cloud Run | `firebase/firebase.json` |
| The app (Tomcat + servlets) | Google Cloud Run, built from this repository's `Dockerfile` | `Dockerfile` |
| The database | Aiven free MySQL | `db/schema.sql` (run once) |

Cloud Run gets the database settings from environment variables, so no password is in the code:
`OES_DB_URL` (e.g. `jdbc:mysql://HOST:PORT/oes_db?sslMode=REQUIRED&serverTimezone=UTC`), `OES_DB_USER`, `OES_DB_PASSWORD`.

- Firebase Hosting passes only a cookie named `__session` to the app, so the session cookie uses that name (`web.xml`).
  The "Remember me" cookies are dropped by Firebase, so that box has no effect on the online version.
- Sessions live in Tomcat's memory: set Cloud Run to **max 1 instance** with **session affinity** on.
- Deploy the address: in `firebase/`, run `npx firebase-tools deploy --only hosting --project <project-id>`.
