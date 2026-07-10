# Employee Management System (EMS)

A production-grade **microservices** platform for managing employees, departments,
payroll, and leave — built with **Java 21**,
**Spring Boot 3.3**, **Spring Cloud 2023.0.x**, **MySQL**, and **Docker**.

It demonstrates enterprise patterns end-to-end: Clean/Layered Architecture, SOLID,
DTO + mapper pattern, global exception handling, centralized service discovery,
an API Gateway as the single entry point, JWT security, OpenFeign inter-service
communication with Resilience4j fallbacks, distributed tracing, and full
containerization.

---

## 1. Services & Ports

| Service | Port | Database | Responsibility |
|---|---|---|---|
| **eureka-server** | 8763 | — | Service registry / discovery |
| **api-gateway** | 8080 | — | Single entry point, JWT validation, routing, logging |
| **auth-service** | 8099 | `auth_db` | Registration, login, JWT issuance & validation, roles |
| **employee-service** | 5000 | `employee_db` | Employee CRUD, search, pagination; Feign → department |
| **department-service** | 8083 | `department_db` | Department CRUD |
| **payroll-service** | 8084 | `payroll_db` | Payroll generation & salary calculation; Feign → employee |
| **leave-service** | 8085 | `leave_db` | Apply/approve/reject leave, balances; Feign → employee |
| **notification-service** | 8087 | `notification_db` | Event-driven notifications (RabbitMQ/Kafka-ready) |

**Observability:** Zipkin `9411`, Prometheus `9090`, Grafana `3000`.

Only **8080** (gateway) and **8763** (Eureka dashboard) are meant for external use.
Business services are reachable **only** through the gateway.

---

## 2. Tech Stack

Java 21 · Spring Boot 3.3.5 · Spring Cloud 2023.0.3 ·
Spring Security · Spring Data JPA / Hibernate · MySQL 8 · JWT (jjwt 0.12.6) ·
OpenFeign · Resilience4j · Lombok ·
springdoc-openapi (Swagger UI) · Actuator · Micrometer Tracing + Zipkin (Brave) ·
Prometheus · Grafana · Docker / Docker Compose · Maven · JUnit 5 · Mockito.

---

## 3. Architecture

See **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** for the full architecture
diagram and sequence diagrams (auth flow, employee creation, leave, payroll,
tracing). High level:

```
Client → API Gateway → { Auth, Employee, Department, Payroll, Leave, Notification }
                              │            │           │
                          Feign calls (Employee→Department, Payroll→Employee, Leave→Employee)
All services ⇄ Eureka (discovery)   ·   All services → Zipkin (tracing)   ·   one DB per service
```

---

## 4. Running the Whole Stack (one command)

**Prerequisites:** Docker Desktop (with Compose v2). Nothing else needs to be
installed locally — services are built inside multi-stage Docker images.

```bash
# From the project root (c:\SpringBoot)
docker compose up --build
```

Then open:

| UI | URL |
|---|---|
| Eureka dashboard | http://localhost:8763 |
| API Gateway | http://localhost:8080 |
| Zipkin | http://localhost:9411 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin/admin) |
| Swagger (per service, via gateway host) | e.g. http://localhost:8081/swagger-ui.html |

Stop everything:

```bash
docker compose down          # keep data
docker compose down -v       # also wipe MySQL volume
```

> **JWT secret:** the gateway and auth-service share one `JWT_SECRET`. Compose
> injects the same value into both. Override it in production via an env var or
> `.env` file (`JWT_SECRET=...`).

---

## 5. Running a Single Service Locally (dev)

Each service is an **independent Maven project**. With a local MySQL and Eureka
running:

```bash
cd employee-service
mvn spring-boot:run
```

Config is environment-driven with sensible localhost defaults
(`EUREKA_URI`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `ZIPKIN_URI`, `JWT_SECRET`).
Run `docker compose up mysql eureka-server zipkin` first to get the dependencies.

---

## 6. Authentication & Authorization

Roles: **ADMIN**, **HR**, **EMPLOYEE**.

| Capability | Role |
|---|---|
| Create departments | ADMIN |
| Create employees, manage payroll | HR |
| View own profile, apply for leave | EMPLOYEE |

A default admin is seeded on first start of auth-service:
`admin / Admin@123`.

### Quick start with curl

```bash
# 1) Login (open route)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'
# -> { "token": "<JWT>", "role": "ADMIN", ... }

# 2) Call a secured route through the gateway
TOKEN=<paste JWT>
curl http://localhost:8080/api/employees \
  -H "Authorization: Bearer $TOKEN"
```

The gateway validates the JWT (local HS256 verification with the shared secret),
rejects invalid/missing tokens with **401**, and forwards the identity to
downstream services via `X-Auth-User` / `X-Auth-Role` headers.

---

## 7. API Overview (through the gateway, prefix `/api`)

| Area | Method & Path | Notes |
|---|---|---|
| Auth | `POST /api/auth/register` | Open |
| Auth | `POST /api/auth/login` | Open, returns JWT |
| Auth | `GET  /api/auth/me` | Current user |
| Employees | `POST /api/employees` | Auto employee code |
| Employees | `GET /api/employees?page=&size=&sort=` | Paginated + sorted |
| Employees | `GET /api/employees/{id}` | Enriched with department (Feign) |
| Employees | `GET /api/employees/search?keyword=` | Search |
| Employees | `PUT /api/employees/{id}` | Update |
| Employees | `DELETE /api/employees/{id}` | Disabled (endpoint commented out) |
| Departments | `POST/GET/GET{id}/PUT{id}/DELETE{id} /api/departments` | CRUD |
| Payroll | `POST /api/payroll` | Generate + calculate |
| Payroll | `GET /api/payroll/employee/{employeeId}` | History |
| Payroll | `GET{id}/PUT{id}/DELETE{id} /api/payroll` | |
| Leave | `POST /api/leaves` | Apply |
| Leave | `PUT /api/leaves/{id}/approve` \| `/reject` | Decision |
| Leave | `GET /api/leaves/employee/{id}` | History |
| Leave | `GET /api/leaves/balance/{id}` | Balances |
| Notification | `POST /api/notifications/events/*` | Event intake |

Every service ships **Swagger UI** at `/swagger-ui.html` with documented
operations, examples, and the bearer-token security scheme.

---

## 8. Standardized Error Response

All services return a consistent error body via `@RestControllerAdvice`:

```json
{
  "timestamp": "2026-07-06T10:15:30.123",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id: 42",
  "path": "/employees/42"
}
```

Custom exceptions: `ResourceNotFoundException` (404), `BusinessException` (409),
`ValidationException` (400), `AuthenticationException` (401). Bean-validation
failures return field-level details.

---

## 9. Inter-Service Communication (OpenFeign)

| Caller | Callee | Purpose | Fallback |
|---|---|---|---|
| employee-service | department-service | Enrich employee with department | "Unavailable" department |
| payroll-service | employee-service | Validate & enrich payroll | Placeholder employee |
| leave-service | employee-service | Validate & enrich leave | Placeholder employee |

Feign clients resolve targets via Eureka (`lb://service-name`) and are wrapped
with **Resilience4j** circuit breakers so a downstream outage degrades gracefully
instead of cascading.

---

## 10. Observability

- **Tracing:** Micrometer Tracing + Brave, reported to **Zipkin**. `traceId`/`spanId`
  in every log line.
- **Correlation Id:** `X-Correlation-Id` created at the gateway, propagated to all
  services and echoed in logs (MDC).
- **Metrics:** `/actuator/prometheus` on every service, scraped by **Prometheus**,
  visualized in **Grafana**.
- **Health:** `/actuator/health` (used by Docker healthchecks).

---

## 11. Project Structure

```
SpringBoot/
├── docker-compose.yml
├── README.md
├── docs/ARCHITECTURE.md          # diagrams
├── monitoring/prometheus.yml
├── eureka-server/
├── api-gateway/
├── auth-service/
├── employee-service/
├── department-service/
├── payroll-service/
├── leave-service/
└── notification-service/
```

Each business service follows a clean, layered package layout:

```
src/main/java/com/ems/<service>/
├── config/       # Swagger, beans, security
├── controller/   # REST endpoints (thin)
├── service/      # interfaces + impl/ (business logic)
├── repository/   # Spring Data JPA
├── entity/       # JPA entities
├── dto/          # request/response DTOs + ApiResponse
├── mapper/       # entity <-> DTO
├── exception/    # custom exceptions + GlobalExceptionHandler
├── security/     # (auth-service) JWT, filters, security config
├── client/       # (Feign callers) Feign clients + fallbacks
└── util/         # correlation-id filter, helpers
```

---

## 12. Testing

- **Unit tests:** JUnit 5 + Mockito for the service layer (business logic, salary
  calculation, state transitions, Feign fallbacks with mocked clients).
- **Controller tests:** `@WebMvcTest` slice tests with `MockMvc`.
- Run per service:

```bash
cd employee-service
mvn test
```

> Coverage: aim for ≥80% on the service layer. Add `jacoco-maven-plugin` to each
> `pom.xml` and run `mvn verify` to produce a coverage report at
> `target/site/jacoco/index.html`. (Wiring JaCoCo is a one-line plugin addition
> per service.)

---

## 13. Extending to a Message Broker

`notification-service` uses a pluggable event abstraction
(`NotificationEventPublisher` / dispatcher). Today it runs in-process via Spring's
`ApplicationEventPublisher`. To move to **RabbitMQ** or **Kafka**, provide an
alternative publisher/listener bean (`@RabbitListener` / `@KafkaListener`) — no
business logic changes required. The integration points are documented in the
service's Javadoc.

---

## 14. Deliverables Checklist

Folder structure ✓ · Maven `pom.xml` per service ✓ · DB schemas (JPA entities,
auto-DDL) ✓ · Entities ✓ · DTOs ✓ · Repositories ✓ · Service layer ✓ ·
Controllers ✓ · Security config + JWT ✓ · Feign clients + fallbacks ✓ · Gateway
config ✓ · Eureka config ✓ · Dockerfiles ✓ · docker-compose ✓ · Swagger config ✓ ·
Unit tests ✓ · README ✓ · Sequence & architecture diagrams ✓.
"# Spring-Boot-Application" 
"# Spring-Boot-Application" 
# Spring-Boot-Application-test
"# Spring-Boot-Application-test" 
