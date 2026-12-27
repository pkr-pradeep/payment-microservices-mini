# VISAFlow — Progress Tracker

> Status reflects repository inspection and setup confirmed in conversation. Source-code presence does not prove successful local runtime behavior. Mark tasks complete only with evidence.

## Project baseline
- [x] GitHub repository identified: https://github.com/pkr-pradeep/payment-microservices-mini
- [x] Java 17 and Spring Boot 3.3.5 verified in root Maven POM.
- [x] Maven multi-module structure verified.
- [x] Eight application modules and two shared library modules verified.
- [x] Service ports 8081–8088 documented in README.

## PostgreSQL local setup
- [x] PostgreSQL installed on Windows; pgAdmin connected to PostgreSQL 17.
- [x] Role `visaflow_app` created.
- [x] Seven databases created: `visaflow_orders`, `visaflow_payments`, `visaflow_network`, `visaflow_issuer_a`, `visaflow_issuer_b`, `visaflow_notifications`, `visaflow_inventory`.
- [x] pgAdmin connection to `visaflow_orders` using `visaflow_app` shown.

## Password-file configuration
- [x] Shared module `visaflow-database-config` exists.
- [x] `DatabasePasswordEnvironmentPostProcessor` exists.
- [x] Spring registration through `META-INF/spring.factories` exists.
- [x] Password-file tests exist in the shared module.
- [x] Seven persistence-owning service POMs include the shared module (repository inspection).
- [x] Acquirer does not include the database config module and is stateless in the initial design.
- [ ] Run shared-module tests locally.
- [ ] Verify missing, unreadable, and empty password-file behavior locally.
- [ ] Start all seven DB-owning services with the external password file.
- [ ] Verify no password is logged or committed.

## Service database configuration
- [x] Dedicated URL variables documented: `ORDERS_DB_URL`, `PAYMENTS_DB_URL`, `NETWORK_DB_URL`, `ISSUER_A_DB_URL`, `ISSUER_B_DB_URL`, `NOTIFICATIONS_DB_URL`, `INVENTORY_DB_URL`.
- [x] Generic `DB_URL` fallback documented.
- [x] `DB_USERNAME` and `DB_PASSWORD_FILE` documented.
- [ ] Verify each service connects only to its own database.
- [ ] Verify expected tables are created and persisted.
- [ ] Verify Acquirer starts without database variables.

## Local utilities and IDE
- [ ] Add/test `scripts/VISAFlow-Launcher.bat`.
- [ ] Add/test `scripts/VISAFlow-Stop.bat`.
- [ ] Verify launcher uses exact module names and installs Maven dependencies.
- [ ] Verify stopper asks for confirmation and targets only ports 8081–8088.
- [ ] Create local `.env` if desired and configure IntelliJ EnvFile support or per-run environment variables.
- [ ] Commit `.env.example` only; keep `.env` and password file out of Git.
- [ ] Create and verify one IntelliJ run configuration per service.

## Build and runtime validation
- [ ] Run `mvn clean verify` and record result.
- [ ] Start Merchant Order (8081), Acquirer (8082), Merchant Payment (8083), VISA Network (8084), Issuer A (8085), Issuer B (8086), Notification (8087), and Inventory (8088).
- [ ] Verify API availability and correct database ownership for each service.

## Core payment flow
- [ ] Create a simulated Bank A account with a `SIM-A-...` token.
- [ ] Create an order and authorize a Bank A payment.
- [ ] Verify Bank A routing and response propagation.
- [ ] Repeat with a `SIM-B-...` token and verify Bank B routing.
- [ ] Verify payment/order/network transaction states in their owning databases.
- [ ] Verify unknown prefixes fail without calling either issuer.
- [ ] Document API request/response examples and current limitations.

## Later phases
- [ ] Define payment state transitions and idempotency.
- [ ] Test duplicate requests and ambiguous timeout outcomes.
- [ ] Add downstream timeouts and safe bounded retry/backoff.
- [ ] Add Resilience4j circuit breaker and bulkhead; test Bank B independence from Bank A failure.
- [ ] Add Testcontainers integration tests.
- [ ] Add Dockerfiles and Docker Compose.
- [ ] Deploy to Kubernetes and mount Secret as a file via `DB_PASSWORD_FILE`.
- [ ] Add structured logs, metrics, and distributed tracing.
- [ ] Evaluate Kafka/outbox/Saga only for concrete requirements.
- [ ] Add reversal, clearing, settlement, reconciliation, and refund simulations.

## Immediate next steps
1. Add these docs, `.env.example`, and scripts to the repository.
2. Run `mvn clean verify` locally and record the result.
3. Launch VISA Network through the launcher and verify its DB connection.
4. Test the remaining services individually.
5. Run Bank A and Bank B authorization journeys.

## Work log
| Date | Work / evidence | Result | Next action |
|---|---|---|---|
| 2026-12-27 | PostgreSQL 17 setup, role and seven databases confirmed in conversation. GitHub inspection confirmed Java 17, Spring Boot 3.3.5, ten Maven modules, eight ports, dedicated DB URL variables, and shared password-file loader source/tests. | Source implementation exists; local full build and service connectivity have not yet been verified. | Run Maven verification and start services individually. |
