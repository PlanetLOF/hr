# HR Platform

Modular monolith for **Employees, Attendance, Time Off, Payroll and Recruitment**, built with Java 25 and Spring Boot 4 on PostgreSQL. Payroll is designed for the **Myanmar** jurisdiction (MMK, Yangon time zone, annual Union Tax Law configuration).

## Stack

| Concern | Choice |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2 |
| Modularity | Spring Modulith 2.2 (boundaries verified in tests) |
| Build | Maven |
| Database | PostgreSQL 18 (+ Flyway migrations) |
| Security | Spring Security: HTTP Basic in `dev`, OIDC/JWT in `prod` |

## Modules

| Module | Status | Responsibility |
|---|---|---|
| `employees` | Implemented | Employee master data, effective-dated contracts and assignments, org units, positions, locations |
| `attendance` | Implemented | Clock events, work schedules, holiday calendar, timesheets, absences mirrored from Time Off |
| `timeoff` | Implemented | Leave types/policies, balance ledger, request approval workflow, monthly accrual |
| `payroll` | Implemented | Compensation, statutory tables, pay runs, Myanmar calculator, payslips |
| `recruitment` | Implemented | Requisitions, postings, candidates, pipeline, interviews, offers |

Modules communicate through published events (Spring Modulith event registry = transactional outbox). Cross-module reads go through each module's `api` package only. `employees` is the upstream master-data module; it depends on no other business module.

## Running locally

Prerequisites: JDK 25, Maven 3.10+, PostgreSQL 18 (or Docker).

```bash
# 1. Configure local DB credentials (optional; defaults match the app)
cp .env.example .env

# 2. Start PostgreSQL (creates the app DB and hr_test)
docker compose up -d

# 3. Run the application (dev profile is the default)
DB_PASSWORD=${POSTGRES_PASSWORD:-hr} ./mvnw spring-boot:run
```

Without Docker, point the app at any PostgreSQL and create the databases:

```sql
CREATE ROLE hr LOGIN PASSWORD 'hr';
CREATE DATABASE hr_platform OWNER hr;
CREATE DATABASE hr_test OWNER hr;
```

The app defaults to `jdbc:postgresql://localhost:5433/hr_platform` (see `docker-compose.yml`). Override with environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/hr_platform` | Application database |
| `DB_USER` / `DB_PASSWORD` | `hr` / `hr` | Database credentials |
| `OIDC_ISSUER_URI` | – | Required in `prod` profile (e.g. Keycloak realm URL) |
| `CORS_ALLOWED_ORIGINS` | dev: `http://localhost:3000,http://localhost:5173`; prod: none | Comma-separated browser origins allowed to call the API |
| `RATE_LIMIT_ENABLED` / `RATE_LIMIT_REQUESTS_PER_MINUTE` | `true` / `120` | In-memory per-IP rate limit for `/api/**` (use a shared store when scaling out) |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_AUDIENCES` | – | Optional JWT audience validation (comma-separated) in `prod` |
| `TEST_DB_URL` / `TEST_DB_USER` / `TEST_DB_PASSWORD` | `hr_test` on localhost:5433 / `hr` / `hr` | Integration-test database |

### Dev credentials (HTTP Basic)

| User | Password | Roles |
|---|---|---|
| `admin` | `admin` | HR_ADMIN, PAYROLL_ADMIN, MANAGER, RECRUITER, EMPLOYEE |
| `manager` | `manager` | MANAGER, EMPLOYEE |
| `employee` | `employee` | EMPLOYEE |

For production, run with `SPRING_PROFILES_ACTIVE=prod` and configure `OIDC_ISSUER_URI`; realm roles from `realm_access.roles` are mapped to `ROLE_*` authorities.

## API examples

```bash
AUTH="-u admin:admin"

# Reference data
curl $AUTH -H 'Content-Type: application/json' \
  -d '{"code":"ENG","name":"Engineering"}' localhost:8080/api/v1/org-units

curl $AUTH -H 'Content-Type: application/json' \
  -d '{"code":"SE","title":"Software Engineer","orgUnitId":"<org-unit-id>"}' localhost:8080/api/v1/positions

# Hire
curl $AUTH -H 'Content-Type: application/json' \
  -d '{"employeeNumber":"E001","firstName":"Aung","lastName":"Kyaw","email":"aung@example.com",
       "hireDate":"2026-01-05","orgUnitId":"<org-unit-id>","positionId":"<position-id>"}' \
  localhost:8080/api/v1/employees

# Contract / reassignment / termination
curl $AUTH -H 'Content-Type: application/json' \
  -d '{"type":"PERMANENT","startDate":"2026-01-05","weeklyHours":40}' \
  localhost:8080/api/v1/employees/<id>/contracts

curl $AUTH -H 'Content-Type: application/json' \
  -d '{"orgUnitId":"<org-unit-id>","positionId":"<position-id>","validFrom":"2026-06-01"}' \
  localhost:8080/api/v1/employees/<id>/assignments

curl $AUTH -H 'Content-Type: application/json' \
  -d '{"terminationDate":"2026-12-31"}' localhost:8080/api/v1/employees/<id>/terminate
```
