# CareerPilot AI

## Overview

CareerPilot AI is a production-style full-stack career assistant for tracking job applications, uploading PDF resumes, comparing resumes against job descriptions, generating AI Resume Match Scores, practicing mock interviews, and reviewing interview performance.

## Problem Statement

Students and early-career candidates often manage applications, resumes, and interview preparation in disconnected tools. CareerPilot AI brings those workflows into one secure dashboard with AI-assisted resume and interview feedback.

## Features

- JWT authentication with BCrypt password hashing
- User-owned job application CRUD with status tracking
- PDF resume upload and text extraction using Apache PDFBox
- Resume-to-job analysis through a backend `AIService` abstraction
- AI Resume Match Score with matched skills, missing skills, recommendations, and interview topics
- Mock interview generation with 5 technical, 3 coding, and 2 HR questions
- AI answer evaluation and interview report scoring
- Dashboard statistics from database data
- Responsive React/Tailwind SaaS UI with dark mode, loading states, empty states, charts, and reusable components
- MySQL Docker Compose setup
- Springdoc OpenAPI available at `/swagger-ui.html`

## Architecture

```mermaid
flowchart LR
  React["React + Vite Frontend"] --> Axios["Axios API Client"]
  Axios --> Spring["Spring Boot REST API"]
  Spring --> Security["Spring Security + JWT"]
  Spring --> Services["Service Layer"]
  Services --> JPA["Spring Data JPA"]
  JPA --> MySQL["MySQL 8"]
  Services --> AI["AIService Abstraction"]
  AI --> LLM["OpenAI-compatible LLM API"]
```

## Technology Stack

Frontend: React, Vite, JavaScript, Tailwind CSS, React Router, Axios, Recharts, Lucide React.

Backend: Java 17+, Spring Boot 3, Maven, Spring Web, Spring Data JPA, Spring Security, Bean Validation, MySQL Driver, Lombok, Apache PDFBox, Springdoc OpenAPI.

Database: MySQL 8+.

## Project Structure

```text
careerpilot/
  backend/
  frontend/
  database/
  docs/
  docker-compose.yml
  README.md
```

## Setup Instructions

1. Install Java 17 or newer.
2. Use the included Maven Wrapper from `backend/`. A system Maven install is optional.
3. Install Node.js 20+.
4. Start MySQL with Docker:

```powershell
cd "C:\Users\shrey\OneDrive\Documents\AI CareerPilot\careerpilot"
docker compose up -d
```

5. Copy env examples:

```powershell
Copy-Item backend\.env.example backend\.env
Copy-Item frontend\.env.example frontend\.env
```

## Environment Variables

Backend:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `AI_API_KEY`
- `AI_BASE_URL`
- `AI_MODEL`
- `FRONTEND_ORIGIN`

Frontend:

- `VITE_API_BASE_URL`

## Running Backend

If Spring Boot says `Port 8080 was already in use`, another backend instance is already running. Either use the running backend or stop it first:

```powershell
cd "C:\Users\shrey\OneDrive\Documents\AI CareerPilot\careerpilot"
.\STOP_BACKEND_PORT_8080.bat
```

```powershell
cd "C:\Users\shrey\OneDrive\Documents\AI CareerPilot\careerpilot\backend"
.\mvnw.cmd spring-boot:run
```

The API runs on [http://localhost:8080](http://localhost:8080).

On first startup, the backend seeds an idempotent demo workspace unless `DEMO_SEED_ENABLED=false`.

Demo account:

- Email: `demo@careerpilot.ai`
- Password: `Demo@12345`

On macOS/Linux/Git Bash:

```bash
cd backend
./mvnw spring-boot:run
```

## Running Frontend

```powershell
cd "C:\Users\shrey\OneDrive\Documents\AI CareerPilot\careerpilot\frontend"
npm install
npm run dev
```

The app runs on [http://localhost:5173](http://localhost:5173).

## Running MySQL

The included Compose file creates:

- Database: `careerpilot`
- User: `careerpilot`
- Password: `careerpilot`
- Root password: `root`

Schema documentation is in `database/schema.sql`. Hibernate uses `ddl-auto=update` for local development.

## AI Configuration

Set `AI_API_KEY`, `AI_BASE_URL`, and `AI_MODEL` in `backend/.env` or your shell environment. The backend uses an OpenAI-compatible `/chat/completions` request through `AIService`.

If no AI key is configured, the app uses a deterministic fallback for local demo setup. It does not train or run a local model.

## Demo Data

The backend includes an idempotent demo-data seeder controlled by `DEMO_SEED_ENABLED`.

When enabled, startup creates or reuses:

- Demo user: `demo@careerpilot.ai`
- Multiple realistic job applications across software, backend, full-stack, data, and AI roles
- A realistic extracted resume record
- Resume analyses with match scores, matched skills, missing skills, recommendations, and interview topics
- A completed mock interview with evaluated questions

Running the backend multiple times does not duplicate the demo user or the same sample records.

## API Documentation

Authentication:

- `POST /api/auth/register`
- `POST /api/auth/login`

Jobs:

- `GET /api/jobs`
- `GET /api/jobs/{id}`
- `POST /api/jobs`
- `PUT /api/jobs/{id}`
- `PATCH /api/jobs/{id}/status`
- `DELETE /api/jobs/{id}`

Resumes:

- `POST /api/resumes/upload`
- `GET /api/resumes`
- `GET /api/resumes/{id}`
- `DELETE /api/resumes/{id}`

Analysis:

- `POST /api/analysis/resume`
- `GET /api/analysis`
- `GET /api/analysis/{id}`

Interviews:

- `POST /api/interviews/generate`
- `GET /api/interviews`
- `GET /api/interviews/{id}`
- `POST /api/interviews/{id}/questions/{questionId}/answer`
- `GET /api/interviews/{id}/report`

Dashboard:

- `GET /api/dashboard/stats`

Swagger UI:

- `GET /swagger-ui.html`

## Security

- Passwords are hashed with BCrypt.
- APIs are stateless and protected with JWT.
- Public endpoints are limited to register/login and Swagger docs.
- Services verify ownership using the authenticated user from Spring Security.
- Error responses use a consistent JSON shape and do not expose stack traces.
- Passwords and JWT tokens are never sent to the AI service.

## Testing

Backend tests cover:

- registration
- login
- password hashing
- protected job access
- job ownership
- resume file validation
- resume analysis fallback scoring
- answer evaluation bounds

Run:

```powershell
cd backend
.\mvnw.cmd clean test
```

On macOS/Linux/Git Bash:

```bash
cd backend
./mvnw clean test
```

Frontend build:

```powershell
cd frontend
npm run build
```

## Screenshots

Run the frontend locally and open `/login`, then register a user to enter the dashboard. Add jobs and resumes to populate charts and reports.

## Known Limitations

- Maven was not installed in the current workspace environment, so backend tests could not be executed here.
- The initial frontend bundle is above Vite's 500 kB warning threshold because routes are not code-split yet.
- The local AI fallback is for setup/demo continuity only; production-quality analysis should use a configured LLM API key.
- Seed data is not inserted automatically.

## Future Enhancements

- Add route-level code splitting.
- Add refresh tokens and token expiry handling in the frontend.
- Add pagination for large job/resume/interview lists.
- Add downloadable PDF interview reports.
- Add a development seed profile.
- Add CI with backend tests and frontend build.

## Author

Shrey
