# Smart Employee Management & Recruitment Platform

A full-stack enterprise HR operations and Applicant Tracking System (ATS) built with **Spring Boot 3.3.5**, **MySQL**, **Spring Security (JWT)**, and **React (Vite)**. The platform unifies workforce management (departments, employees, attendance, leaves, tasks, notifications, CSV reporting) and end-to-end recruitment (job openings, candidate profiles, resume uploads, application status tracking, and interview scheduling) inside a clean, role-aware light-theme workspace.

**Repository:** [https://github.com/drahul-18/Smart-Employee-Management-Recruitment-Platform](https://github.com/drahul-18/Smart-Employee-Management-Recruitment-Platform)

---

## Key Features

### Authentication & Role-Based Access Control (RBAC)
* **JWT Stateless Authentication** with Spring Security and role-based endpoint protection (`ROLE_ADMIN`, `ROLE_HR`, `ROLE_EMPLOYEE`, `ROLE_CANDIDATE`).
* Self-service candidate registration (`POST /api/auth/register`) and staff/admin login (`POST /api/auth/login`).
* Default seeded system administrator account on startup for immediate setup.

### Workforce & HR Management
* **Departments:** Create, update, list, and manage organizational units (`ENG`, `HR`, `OPS`, etc.).
* **Employees:** Full employee directory with search/pagination, department assignment, activation status, and CSV export.
* **Attendance Tracking:** Daily check-in/check-out logging, attendance status (`PRESENT`, `ABSENT`, `HALF_DAY`, `ON_LEAVE`), and employee history views.
* **Leave Management:** Leave applications (`CASUAL`, `SICK`, `EARNED`, `EMERGENCY`) with HR/Admin approval/rejection workflows and automated user notifications.
* **Task Management:** Assign prioritized tasks (`LOW`, `MEDIUM`, `HIGH`, `URGENT`) to employees and track progress (`PENDING`, `IN_PROGRESS`, `COMPLETED`, `OVERDUE`).

### Recruitment & Applicant Tracking (ATS)
* **Job Openings:** Publish, update, filter (by department, status, location, keyword), and manage vacancies (`OPEN`, `CLOSED`, `ON_HOLD`).
* **Candidate Profiles & Resume Uploads:** Manage candidate skills, education, experience, expected salary, and upload resumes/documents via `multipart/form-data`.
* **Application Pipeline & Audit Trail:** One-click job applications with full status progression (`APPLIED` → `RESUME_SCREENING` → `SHORTLISTED` → `INTERVIEW_SCHEDULED` → `INTERVIEW_COMPLETED` → `SELECTED` / `OFFER_RELEASED` / `JOINED` / `REJECTED`) and timestamped `statusHistory`.
* **Interview Scheduling:** Schedule `TECHNICAL`, `HR`, or `MANAGERIAL` interviews (`ONLINE` or `OFFLINE`) with automatic candidate notifications.

### Analytics Dashboard & CSV Reports
* Real-time KPI summary cards across headcount, departments, leaves, tasks, open roles, and recruitment funnel conversion.
* One-click CSV report downloads for **Employees** (`/api/reports/employees/csv`) and **Job Openings** (`/api/reports/jobs/csv`).
* Interactive **Swagger UI / OpenAPI** documentation at `/swagger-ui/index.html`.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 17+, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Hibernate 6.5.3, Spring Security, JJWT, Bean Validation, Lombok, Springdoc OpenAPI (Swagger UI) |
| **Database** | MySQL 8+ (HikariCP connection pooling) |
| **Frontend** | React, Vite, React Router DOM, Axios (light-theme responsive dashboard) |

---

## Project Structure

```text
smart-hr-recruitment-platform/
├── backend/
│   ├── src/main/java/com/quillance/smart_hr_recruitment_platform/
│   │   ├── config/          # SecurityConfig, CorsConfig, DataInitializer, OpenApiConfig
│   │   ├── controller/      # REST controllers for Auth, HR, Recruitment, Reports
│   │   ├── dto/             # Request/Response Java records
│   │   ├── entity/          # JPA entities & domain enums
│   │   ├── exception/       # GlobalExceptionHandler & custom exceptions
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── security/        # JwtService & JwtAuthenticationFilter
│   │   └── service/         # Business logic & workflow services
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── api/             # Axios instance with JWT request interceptor
│   │   ├── context/         # AuthContext state & token persistence
│   │   ├── pages/           # Login & Dashboard views
│   │   ├── App.jsx          # Main multi-tab workspace & routing
│   │   └── index.css        # Light-theme global styles
│   └── package.json
├── .gitignore
└── README.md