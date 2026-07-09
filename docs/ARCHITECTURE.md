# EMS — Architecture & Diagrams

## 1. System Architecture

```mermaid
flowchart TB
    Client["🖥️ Client / Frontend (SPA, Postman)"]

    subgraph Edge
        GW["API Gateway :8080<br/>Spring Cloud Gateway<br/>• JWT validation<br/>• Routing (StripPrefix)<br/>• Correlation-Id + logging"]
    end

    subgraph Services["Business Microservices"]
        AUTH["Auth Service :8081<br/>JWT issue/validate<br/>auth_db"]
        EMP["Employee Service :8082<br/>employee_db"]
        DEPT["Department Service :8083<br/>department_db"]
        PAY["Payroll Service :8084<br/>payroll_db"]
        LEAVE["Leave Service :8085<br/>leave_db"]
        NOTIF["Notification Service :8086<br/>notification_db"]
    end

    EUREKA["Eureka Server :8763<br/>Service Discovery"]

    subgraph Data["Persistence"]
        MYSQL[("MySQL 8<br/>one schema per service")]
    end

    subgraph Obs["Observability"]
        ZIPKIN["Zipkin :9411"]
        PROM["Prometheus :9090"]
        GRAF["Grafana :3000"]
    end

    Client -->|HTTPS /api/**| GW
    GW -->|lb://| AUTH & EMP & DEPT & PAY & LEAVE & NOTIF

    EMP -.OpenFeign.-> DEPT
    PAY -.OpenFeign.-> EMP
    LEAVE -.OpenFeign.-> EMP
    EMP -.event.-> NOTIF
    LEAVE -.event.-> NOTIF
    PAY -.event.-> NOTIF

    AUTH & EMP & DEPT & PAY & LEAVE & NOTIF & GW -->|register/discover| EUREKA
    AUTH & EMP & DEPT & PAY & LEAVE & NOTIF --> MYSQL
    AUTH & EMP & DEPT & PAY & LEAVE & NOTIF & GW -->|traces| ZIPKIN
    PROM -->|scrape /actuator/prometheus| Services
    GRAF --> PROM
```

**Key rules**
- The gateway is the *only* publicly exposed application port. Business services are unreachable from outside the Docker network.
- Every service owns its database (database-per-service). No cross-service DB access.
- Inter-service calls go through **OpenFeign + Eureka** (client-side load balancing) with **Resilience4j fallbacks**.
- Notifications use an **in-process event abstraction** today, swappable for RabbitMQ/Kafka without touching business logic.

## 2. Authentication & Routing Sequence

```mermaid
sequenceDiagram
    actor U as Client
    participant GW as API Gateway
    participant AU as Auth Service
    participant EM as Employee Service

    U->>GW: POST /api/auth/login {username,password}
    GW->>AU: /auth/login (open route)
    AU->>AU: authenticate + sign JWT (HS256)
    AU-->>GW: 200 {token, role}
    GW-->>U: 200 {token, role}

    Note over U,GW: Subsequent secured calls carry Bearer token
    U->>GW: GET /api/employees/1  (Authorization: Bearer <jwt>)
    GW->>GW: validate JWT locally (shared secret)
    alt token valid
        GW->>EM: GET /employees/1 + X-Auth-User, X-Auth-Role
        EM-->>GW: 200 EmployeeResponse
        GW-->>U: 200 EmployeeResponse
    else invalid / missing
        GW-->>U: 401 Unauthorized
    end
```

## 3. Employee Creation with Department Enrichment (Feign)

```mermaid
sequenceDiagram
    actor HR
    participant GW as API Gateway
    participant EM as Employee Service
    participant DE as Department Service
    participant NO as Notification Service

    HR->>GW: POST /api/employees (Bearer, role=HR)
    GW->>EM: /employees
    EM->>EM: generate employeeCode, persist
    EM->>DE: GET /departments/{deptId} (Feign)
    alt department up
        DE-->>EM: DepartmentResponse
    else department down
        Note over EM: Resilience4j fallback → "Unavailable" dept
    end
    EM->>NO: POST /notifications/events/employee-created
    NO->>NO: persist + dispatch notification
    EM-->>GW: 201 EmployeeResponse (+department)
    GW-->>HR: 201 Created
```

## 4. Leave Application & Approval

```mermaid
sequenceDiagram
    actor EMP as Employee
    actor MGR as HR/Manager
    participant GW as API Gateway
    participant LV as Leave Service
    participant EM as Employee Service
    participant NO as Notification Service

    EMP->>GW: POST /api/leaves (apply)
    GW->>LV: /leaves
    LV->>EM: GET /employees/{id} (Feign, validate)
    EM-->>LV: EmployeeDto
    LV->>LV: persist status=PENDING
    LV-->>GW: 201 LeaveResponse
    GW-->>EMP: 201

    MGR->>GW: PUT /api/leaves/{id}/approve
    GW->>LV: /leaves/{id}/approve
    LV->>LV: PENDING -> APPROVED
    LV->>NO: POST /notifications/events/leave-approved
    LV-->>GW: 200 LeaveResponse
    GW-->>MGR: 200
```

## 5. Payroll Generation

```mermaid
sequenceDiagram
    actor HR
    participant GW as API Gateway
    participant PY as Payroll Service
    participant EM as Employee Service
    participant NO as Notification Service

    HR->>GW: POST /api/payroll {employeeId, basicSalary, month}
    GW->>PY: /payroll
    PY->>EM: GET /employees/{id} (Feign)
    EM-->>PY: EmployeeDto
    PY->>PY: HRA=20%, tax=10%, netSalary = basic+allow+bonus-tax
    PY->>PY: persist (unique employeeId+month)
    PY->>NO: POST /notifications/events/payroll-generated
    PY-->>GW: 201 PayrollSummaryResponse
    GW-->>HR: 201
```

## 6. Distributed Tracing / Correlation

Every request gets an `X-Correlation-Id` at the gateway (generated if absent) and
is propagated downstream. Micrometer Tracing adds `traceId`/`spanId` (Brave)
reported to Zipkin. Both appear in each service's structured logs, so a single
business transaction is traceable end-to-end across all services.
