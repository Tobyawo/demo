# Secure API (`com.example.secureapi`) — design, flow, OWASP & 12-factor

End-to-end REST API for managing **resources** (name + description), with Spring Security, validation, JPA + H2 (dev), and Actuator.

## Request flow (high level)

```mermaid
sequenceDiagram
  participant Client
  participant Security as Spring Security
  participant Ctrl as ResourceController
  participant Svc as ResourceService
  participant Repo as SecureResourceRepository
  participant DB as Database (H2 / external)

  Client->>Security: HTTP + Basic Auth
  Security->>Ctrl: Authorized request
  Ctrl->>Svc: create / get / list
  Svc->>Repo: persist / query
  Repo->>DB: JDBC
  DB-->>Repo: rows
  Repo-->>Svc: entities
  Svc-->>Ctrl: DTOs (records)
  Ctrl-->>Client: JSON (+ security headers)
```

## Package layout (layering / SOLID)

| Layer | Package | Responsibility |
|--------|---------|----------------|
| API (adapters) | `com.example.secureapi.api` | HTTP mapping only |
| DTOs | `com.example.secureapi.api.dto` | Input/output contracts; Bean Validation where needed; string length caps from `app.api` in services |
| Application | `com.example.secureapi.service` | Use cases; depends on repository abstraction |
| Domain | `com.example.secureapi.domain` | Entity + invariants |
| Persistence | `com.example.secureapi.repository` | Spring Data JPA |
| Cross-cutting | `com.example.secureapi.config`, `exception` | Security, properties, errors |

- **SRP**: controller does not contain business rules; service does not handle HTTP.
- **OCP**: extend behavior via new service implementations or controllers without changing existing interfaces unnecessarily.
- **LSP**: service interface is substitutable by `ResourceServiceImpl`.
- **ISP**: small `ResourceService` port.
- **DIP**: application depends on `SecureResourceRepository` abstraction, not JDBC.

## OWASP-aligned controls (what is implemented)

| Area | Implementation |
|------|----------------|
| **A01 Broken Access Control** | All `/api/v1/**` require authenticated user with role `USER`; Actuator endpoints locked down except health/info. |
| **A02 Cryptographic failures** | Passwords via Spring `DelegatingPasswordEncoder` (`{bcrypt}...`); override `API_PASSWORD` in prod. |
| **A03 Injection** | JPA parameterized queries; no string concatenation in SQL. |
| **A04 Insecure design** | Stateless API session; UUID primary keys reduce enumerable IDs. |
| **A05 Security misconfiguration** | Security headers (CSP, frame deny, XSS filter, HSTS template); `server.error.*` limits leakage. |
| **A07 Identification & auth failures** | HTTP Basic for demo; replace with OAuth2/OIDC/JWT in production. |
| **A08 Software / data integrity** | Dependencies managed via Maven BOM (Spring Boot parent). |
| **A09 Logging / monitoring failures** | Actuator health + metrics; structured logging via Spring defaults. |
| **A10 SSRF** | N/A for this minimal API. |

**Note:** CSRF is **disabled** for a pure JSON API using stateless sessions — typical for token-based APIs. For browser cookie sessions, enable CSRF appropriately.

## 12-factor mapping

| Factor | How this project applies it |
|--------|-----------------------------|
| **I. Codebase** | One repo, one app (`demo`). |
| **II. Dependencies** | Declared in `pom.xml`; reproducible via Maven. |
| **III. Config** | `application.yml` — externalize via env vars (`DATABASE_URL`, `API_USERNAME`, `API_PASSWORD`, `APP_API_*`, …). |
| **IV. Backing services** | H2 in dev; swap to Postgres/MySQL via `DATABASE_URL` without code changes. |
| **V. Build, release, run** | `mvn package` → runnable JAR; config at runtime. |
| **VI. Processes** | Stateless services; scale horizontally. |
| **VII. Port binding** | HTTP server embedded (Spring Boot). |
| **VIII. Concurrency** | Virtual threads enabled (`spring.threads.virtual.enabled`) on Java 21+. |
| **IX. Disposability** | Fast startup; Actuator probes for k8s. |
| **X. Dev/prod parity** | Same artifact; different config via env. |
| **XI. Logs** | stdout; aggregate via platform. |
| **XII. Admin processes** | Use same release + config for migrations/admin (add Flyway/Liquibase as needed). |

## Java 21 features used

- **Records** for API DTOs (`CreateResourceRequest`, `ResourceResponse`).
- **Virtual threads** (Spring Boot property in `application.yml`).
- **`java.time.Instant`** for timestamps.
- **`ProblemDetail`** (Spring 6) for structured error responses.

## `app.api` (input limits)

`AppApiProperties` binds `app.api.*` and is enforced in `ResourceServiceImpl` / `ProductServiceImpl` via `ApiInputConstraints`. Violations return **400** with `ProblemDetail` (`IllegalArgumentException` handler).

YAML shape (see `application.yml`):

```yaml
app:
  api:
    resource:
      max-name-length: 120
      max-description-length: 2000
    product:
      max-name-length: 200
      max-sku-length: 64
      max-category-length: 80
    query:
      max-keyword-length: 100
      max-category-length: 80
```

**Environment overrides** (relaxed binding): e.g. `APP_API_RESOURCE_MAX_NAME_LENGTH`, `APP_API_PRODUCT_MAX_SKU_LENGTH`, `APP_API_QUERY_MAX_KEYWORD_LENGTH`.

## Testing

| Style | Scope | Stack |
|--------|--------|--------|
| **Unit** | `ApiInputConstraints`, `ResourceServiceImpl`, `ProductServiceImpl` | JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`), AssertJ — mocks for repositories and `ApiInputConstraints` where the class under test is the service. |
| **Integration** | `ResourceControllerIntegrationTest` | `@SpringBootTest` + `MockMvc` / full context (Security, JPA). |

`spring-boot-starter-test` already brings **JUnit Jupiter**, **Mockito**, **AssertJ**, and **MockMvc** helpers.

```bash
mvn test
```

## Local run

```bash
mvn spring-boot:run
```

Default API user (override in production):

- **Username:** `apiuser` (or `API_USERNAME`)
- **Password:** `password` (BCrypt hash in `application.yml`; set `API_PASSWORD` to a `{bcrypt}` hash in prod)

Example:

```bash
curl -u apiuser:password -H "Content-Type: application/json" \
  -d '{"name":"demo","description":"hello"}' \
  http://localhost:8080/api/v1/resources
```

Health (no auth):

```bash
curl http://localhost:8080/actuator/health
```

## Production checklist (short)

1. Set strong `API_USERNAME` / `API_PASSWORD` (`{bcrypt}` encoded).
2. Use a real database URL (`DATABASE_URL`) and disable H2 console.
3. Terminate TLS at ingress / reverse proxy; keep HSTS in sync.
4. Replace Basic auth with OAuth2 Resource Server / OIDC where possible.
5. Add rate limiting (API gateway or Bucket4j) and WAF as needed.
