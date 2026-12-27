# Development Roadmap

The project is intentionally staged for educational development:

1. **Foundation (current):** independent Spring Boot services, synchronous REST authorization, PostgreSQL persistence, issuer-prefix routing, basic validation and status APIs.
2. **Payment lifecycle:** explicit capture/reversal behavior and stronger state-transition rules.
3. **Inventory coordination:** connect order placement and reservation lifecycle to payment outcomes.
4. **Concurrency and consistency:** introduce concurrency control and transaction-boundary exercises as a dedicated phase.
5. **Asynchronous communication:** add event-driven notifications and service integration.
6. **Operational resilience:** introduce retries, timeouts, circuit breaking, observability, and deployment packaging in dedicated phases.

Later phases must not be inferred as implemented in this foundation.
