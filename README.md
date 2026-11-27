# AI Claims Copilot

An enterprise-style insurance claims workflow MVP built with Java 21, Spring Boot, PostgreSQL and React. It combines structured claim intake, PDF text extraction, deterministic policy checks, findings and a human reviewer decision trail.

> **Important:** The default analyzer is rule-based, not a medical AI model or an insurer's adjudication engine. Findings are review prompts. A reviewer makes the final decision. OCR for scanned images and external AI-provider calls are not enabled in this MVP.

## Architecture

- React + Vite + React Router + Axios + Recharts + Lucide
- Spring Boot REST API, Spring Security, JWT, JPA/Hibernate, Bean Validation
- PostgreSQL with Flyway migrations
- Apache PDFBox extracts selectable text from PDFs
- `AIAnalysisProvider` interface with a deterministic `RuleBasedAnalysisProvider` implementation
- Uploaded files stored outside the frontend's public directory

## Run with Docker

Prerequisite: Docker Desktop / Docker Engine with Compose.

```bash
cp .env.example .env
# Change JWT_SECRET in .env before using beyond a local demo
docker compose up --build
```

Open http://localhost:5173. API is at http://localhost:8080. PostgreSQL is exposed on port 5432. Flyway creates the schema and seeds sample users and policies.

## Run locally

1. Create a PostgreSQL database `claimscopilot`, user `claims`, password `claims` (or override environment variables).
2. Backend: `cd backend && mvn spring-boot:run` (Java 21 and Maven 3.9+).
3. Frontend: `cd frontend && npm install && npm run dev`.
4. Set `VITE_API_URL=http://localhost:8080/api` if your API is hosted elsewhere.

## Demo users

- Claims processor: `processor@claimscopilot.demo`
- Reviewer: `reviewer@claimscopilot.demo`
- Admin: `admin@claimscopilot.demo`
- Demo password for all: `password`

The demo users are created at startup with BCrypt-encoded passwords when the user table is empty. These credentials are for local demonstration only. Replace them and use secure secret management before deployment.

## Workflow

1. Sign in as Claims Processor.
2. Create a claim and choose a seeded policy (POL-2025-001, POL-2025-002 or POL-2024-003).
3. Upload PDF/PNG/JPEG evidence (PDF text is extracted when selectable).
4. Submit & analyse. Rules check policy dates, waiting period, coverage limit, date order and basic document text indicators.
5. Open claim details to inspect findings and audit history.
6. Sign out and sign in as Reviewer.
7. Review queue allows approval, rejection or a request for more documents, each requiring a comment.
8. Dashboard and claim status reflect the reviewer decision.

## API

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/login` | Public |
| GET | `/api/dashboard` | Authenticated |
| GET | `/api/claims` | Authenticated |
| POST | `/api/claims` | Authenticated |
| POST | `/api/claims/draft` | Authenticated |
| GET | `/api/claims/{id}` | Authenticated |
| POST | `/api/claims/{id}/documents` | Authenticated multipart `file` |
| POST | `/api/claims/{id}/analyze` | Authenticated |
| GET | `/api/policies` | Authenticated |
| POST | `/api/reviewer/claims/{id}/decision` | Reviewer/Admin |
| GET | `/api/reviewer/claims/{id}/audit` | Reviewer/Admin |

Send `Authorization: Bearer <token>` for protected endpoints. Login request JSON: `{"email":"processor@claimscopilot.demo","password":"password"}`.

## Configuration

- `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
- `JWT_SECRET` (use a random secret of at least 32 bytes)
- `FRONTEND_ORIGIN`
- `UPLOAD_DIR`
- `VITE_API_URL` (frontend build-time)

## Current MVP limitations / next steps

- OCR is not wired; image files are accepted and stored, but their extracted text is empty and the analysis flags that limitation. Add Tesseract integration for scanned PDFs/images.
- No external LLM provider is connected. Add a provider implementation behind `AIAnalysisProvider`, keep it optional, and validate structured outputs before persistence.
- Duplicate-billing and medical-document checks are basic deterministic heuristics, not definitive detection or medical advice.
- Demo seed password hash is intended for the demo password above; replace demo users for production.
- Add comprehensive integration, repository, controller and frontend component tests; the included backend test is a starter smoke test.
- Before production: enforce per-role access to individual claims, malware scanning, encryption/key management, retention controls, rate limiting, observability, stronger audit immutability, pagination and secure deployment secrets.

## Project structure

```text
claims-copilot/
  backend/   Spring Boot API, entities, repositories, security, services, Flyway
  frontend/  React application, pages, reusable components and styles
  docker-compose.yml
  .env.example
```
