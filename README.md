# MedAssist AI

Pharmacy management platform for small medical stores in India: inventory and batch/expiry tracking,
purchases, billing, and an AI store assistant. Architecture: Spring Boot modular monolith + React SPA +
PostgreSQL. See [docs/architecture](docs/architecture/README.md).

**Status:** Phase 1 (foundation). No business features yet. See the
[implementation roadmap](docs/architecture/09-implementation-roadmap.md).

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | 17 | `JAVA_HOME` must point to a JDK 17 (the Maven wrapper uses it) |
| Node.js | 22.12+ (see `frontend/.nvmrc`) | npm 10+ |
| Docker Desktop | with Compose v2+ | PostgreSQL and Testcontainers-based tests |

Maven is not required; use the wrapper (`mvnw` / `mvnw.cmd`).

## First-time setup

```bash
cp .env.example .env          # then edit DB_PASSWORD (any local value)
docker compose up -d          # PostgreSQL 17 (pgvector image) on 127.0.0.1:5432
docker compose ps             # wait until medassist-postgres is "healthy"
```

`.env` is git-ignored. Docker Compose reads it, and so does the backend's `dev` profile.

## Run locally

Backend (http://localhost:8080, `dev` profile; Flyway migrates the database on start-up):

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Frontend (http://localhost:5173; proxies `/api` and `/actuator` to the backend):

```bash
cd frontend
npm install
npm run dev
```

Useful URLs (dev profile):

| URL | What |
|---|---|
| http://localhost:5173 | Web app (system status page) |
| http://localhost:8080/actuator/health | Health (incl. database) |
| http://localhost:8080/actuator/info | Build version |
| http://localhost:8080/swagger-ui.html | API docs (dev profile only) |
| http://localhost:8080/v3/api-docs | OpenAPI JSON (dev profile only) |

## Tests

```bash
./mvnw verify                 # backend: unit, Spring Modulith boundaries, integration (Testcontainers; needs Docker)
cd frontend && npm run lint && npm run typecheck && npm test && npm run build
```

Low-memory machines can cap Maven and the test JVM:

```bash
MAVEN_OPTS="-Xmx384m" ./mvnw verify -DargLine="-Xmx256m"
```

## Configuration

| File | Purpose |
|---|---|
| `src/main/resources/application.yml` | Base config, safe defaults (API docs off, health details hidden) |
| `application-dev.yml` | Local development: imports `./.env`, enables API docs, verbose logging |
| `application-prod.yml` | Production: requires `DB_URL`/`DB_USERNAME`/`DB_PASSWORD`, JSON (ECS) logs |
| `.env.example` | Every environment variable, with placeholders only |

Never commit real credentials. Secrets are supplied as environment variables.

## Repository layout

```
src/main/java/com/medassist/   backend (one package per module; common = shared kernel)
src/main/resources/db/migration Flyway migrations
frontend/                      React + TypeScript + Vite app
docs/                          requirements and architecture
compose.yaml                   local PostgreSQL
```

## Git workflow

`main` (releases, protected) ← `develop` (integration) ← `feature/<phase>-<topic>`. All changes go through
pull requests with review.
