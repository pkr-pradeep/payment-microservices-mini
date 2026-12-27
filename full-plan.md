# VISAFlow — Full Project Plan

> Educational payment-network simulation inspired by card-payment roles. This is not Visa's proprietary architecture, does not connect to Visa or banks, and must never process real card data.

## Mission and technology
Build a working Java microservices system while learning payment authorization, service boundaries, persistence, distributed failure, resilience, testing, containers, and Kubernetes. Keep the first version local and understandable.

- Java 17 only; Spring Boot 3.3.5; Maven multi-module.
- PostgreSQL, Spring Data JPA / Hibernate.
- Synchronous REST for the initial flow.
- JUnit 5 and Mockito; Testcontainers later.
- Windows / PowerShell and IntelliJ IDEA for local development.
- Later: Resilience4j, Docker, Docker Compose, Kubernetes, observability, and Kafka only when justified.

## Current Maven modules and services

| Module | Type | Port | Database |
|---|---|---:|---|
| `visaflow-contracts` | Shared library | — | None |
| `visaflow-database-config` | Shared library | — | None |
| `merchant-order-service` | Service | 8081 | `visaflow_orders` |
| `acquirer-service` | Service | 8082 | None initially |
| `merchant-payment-service` | Service | 8083 | `visaflow_payments` |
| `visa-network-service` | Service | 8084 | `visaflow_network` |
| `issuer-bank-a-service` | Service | 8085 | `visaflow_issuer_a` |
| `issuer-bank-b-service` | Service | 8086 | `visaflow_issuer_b` |
| `notification-service` | Service | 8087 | `visaflow_notifications` |
| `inventory-service` | Service | 8088 | `visaflow_inventory` |

The two shared modules are libraries, not running services. Each persistence-owning service owns its database. Acquirer is stateless in the initial design.

## Authorization journey
1. Merchant Order creates an order.
2. Merchant Payment starts authorization.
3. Merchant Payment calls Acquirer.
4. Acquirer forwards to VISA Network.
5. VISA Network selects the issuer by simulated token prefix.
6. The matching issuer makes the simulated authorization decision.
7. The response returns through VISA Network and Acquirer.
8. Merchant Payment records the result and updates the order.

Notification and Inventory are currently independent APIs and are not integrated into the payment journey.

Routing: `SIM-A-...` → Bank A; `SIM-B-...` → Bank B; unknown prefix → explicit failure. Never reroute a Bank A card to Bank B because Bank A is unavailable. Authorization is not settlement; clearing, settlement, reversal, refunds, and reconciliation are later phases.

## PostgreSQL and credentials
Seven databases: `visaflow_orders`, `visaflow_payments`, `visaflow_network`, `visaflow_issuer_a`, `visaflow_issuer_b`, `visaflow_notifications`, `visaflow_inventory`. Local role: `visaflow_app`.

Keep the actual password outside the repository, e.g. `C:\visaflow-secrets\db-password.txt`. Set `DB_PASSWORD_FILE` to that path. The shared `visaflow-database-config` module reads the file during Spring environment initialization, trims surrounding whitespace, and supplies the datasource password. Missing, unreadable, or empty files should fail startup. Never log, hardcode, or commit the password.

Common variables: `DB_USERNAME`, `DB_PASSWORD_FILE`, and `DB_URL` as fallback.
Dedicated URL variables: `ORDERS_DB_URL`, `PAYMENTS_DB_URL`, `NETWORK_DB_URL`, `ISSUER_A_DB_URL`, `ISSUER_B_DB_URL`, `NOTIFICATIONS_DB_URL`, `INVENTORY_DB_URL`.

For Kubernetes later, mount a Kubernetes Secret as a file and set `DB_PASSWORD_FILE` to its Linux mount path. The Java code should not need to change.

## Local build and run
From the repository root:
```powershell
mvn clean verify
mvn install -DskipTests
```
The install makes shared Maven modules available for individual service runs. Example:
```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_network"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl visa-network-service spring-boot:run
```
The launcher script installs the selected module and its Maven dependencies before starting it.

For IntelliJ, create one Spring Boot run configuration per service. Provide the appropriate database URL, `DB_USERNAME`, and `DB_PASSWORD_FILE`. IntelliJ does not automatically load `.env` in every setup; use a compatible EnvFile plugin or configure variables in each run configuration. Commit `.env.example`, not `.env`.

## Delivery phases and acceptance criteria

### Phase 0 — Repository baseline
Confirm module names, ports, dependencies, endpoints, and current behavior. Run baseline Maven build/tests and record existing failures.

### Phase 1 — Local PostgreSQL
Install PostgreSQL/pgAdmin, create the role and seven databases, verify ownership/connectivity, and create the external password file.

### Phase 2 — Database configuration
Verify all seven persistence-owning services use their own DB, shared password config module, and PostgreSQL driver. Test missing/unreadable/empty password files. Keep Acquirer stateless. Hibernate `ddl-auto=update` is for local learning only; production should use managed migrations.

### Phase 3 — Local service operations
Start each service independently; verify ports, logs, API availability, and database ownership. Test start/stop scripts.

### Phase 4 — Core authorization
Test Bank A and Bank B token paths end to end, response propagation, persisted states, and unknown-prefix rejection.

### Phase 5 — Correctness
Define state transitions, validation, idempotency, duplicate-request behavior, timeout handling, and concurrency tests. A timeout does not prove an issuer rejected or never processed a request. Never blindly retry an authorization that may have succeeded; use idempotency and reconciliation.

### Phase 6 — Resilience
Add explicit timeouts, safe bounded retries/backoff, circuit breakers, bulkheads, rate limits, and fallbacks one at a time with Resilience4j. Prove Bank B keeps working during a Bank A outage, without rerouting Bank A cards.

### Phase 7 — Testing
Add unit, service/controller, REST-boundary, and PostgreSQL Testcontainers integration tests.

### Phase 8 — Docker
Add Dockerfiles and Docker Compose; configure networking, environment, health checks, persistence, and graceful shutdown. Keep secrets out of images.

### Phase 9 — Kubernetes
Add Deployments, Services, ConfigMaps, mounted Secret files, probes, resource requests/limits, rolling updates, and graceful termination. Set `DB_PASSWORD_FILE` to the mounted secret path.

### Phase 10 — Observability and asynchronous evolution
Add structured logs, correlation/trace IDs, metrics, dashboards, and distributed tracing. Consider Kafka/outbox/Saga only when a concrete asynchronous or consistency requirement exists.

### Phase 11 — Payment lifecycle
Add simulated reversal, clearing, settlement, reconciliation, refunds, and disputes as separate flows.

## Learning checkpoints
Java: collections/thread safety, `synchronized`, `ReentrantLock`, `ReadWriteLock`, race conditions, deadlocks, `ExecutorService`, `Callable`, `Future`, `CompletableFuture`, `AtomicInteger`, `BlockingQueue`.

Spring/data: DI and bean lifecycle, configuration, validation, exception handling, JPA, `@Transactional`, propagation, isolation, rollback, optimistic/pessimistic locking.

Distributed systems: service boundaries, partial failure, timeouts, idempotency, retries, duplicate delivery, circuit breakers, bulkheads, eventual consistency, outbox, Saga, reconciliation, observability.

A Java lock protects threads in one JVM; it does not coordinate multiple processes or Kubernetes pods. For each concept explain the problem, simple analogy, place in VISAFlow, code example, failure scenario, and test.

## AI-assisted coding rules
Inspect the repository before editing. Preserve Java 17/Spring Boot 3.3.5. Use exact module names, ports, properties, and APIs. Never read, print, or hardcode the real password. Do not claim tests/build/connectivity succeeded unless run. Report changed files, commands, test results, and manual steps.

## Definition of done
All services run with correct database ownership; both issuer routes work; unknown ranges fail safely; idempotency and payment states are tested; Bank A failure does not interrupt Bank B's own traffic; observability works; Docker Compose runs; and Kubernetes consumes a mounted Secret file without changing application password-loading code.
