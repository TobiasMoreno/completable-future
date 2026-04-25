## Context

The project is a Spring Boot 3 / Java 21 skeleton with dependencies already declared for web, JPA, H2, Actuator, Resilience4j, Lombok, and tests. The README describes a learning lab that should evolve from a sequential implementation to concurrent and resilient implementations.

This change implements only the first baseline. The baseline must be deliberately sequential so later changes can measure and explain the benefit of `CompletableFuture`, custom executors, Spring `@Async`, and resilience patterns.

## Goals / Non-Goals

**Goals:**

- Provide a working `POST /orders` endpoint.
- Model and persist successful orders.
- Simulate external dependencies with deterministic in-process Spring components.
- Execute the dependency calls in a clear sequential order.
- Return enough response data to verify the order and compare processing duration later.
- Add tests that protect the baseline behavior.

**Non-Goals:**

- No `CompletableFuture`, `ExecutorService`, virtual threads, or Spring `@Async`.
- No real HTTP integrations for user, stock, pricing, payment, or notification.
- No Resilience4j annotations or fallback behavior.
- No PostgreSQL runtime configuration.
- No advanced observability beyond simple duration reporting and normal application logs.

## Decisions

1. Use `com.tobias.orderlab` as the application package.

   The README already documents this package structure. Aligning the source tree now keeps future phases readable and avoids carrying the generated `completable.future.example` package into the lab code.

2. Keep a layered structure: `order`, `clients`, and `shared`.

   `order` owns HTTP, service, persistence, DTOs, and domain state. `clients` owns simulated dependency behavior. `shared` owns cross-cutting helpers such as sleep simulation and business exceptions. This mirrors the README and keeps the next phases easy to change in isolation.

3. Use simulated clients as Spring components.

   Each client will introduce predictable latency and simple deterministic rules. This keeps the lab runnable without external services while still making the sequential performance cost visible.

4. Persist only completed orders.

   Failed stock validation or payment processing should return a business error instead of saving a partial order. Later resilience changes can intentionally revisit this behavior if the lab needs pending or failed order states.

5. Measure duration in the service layer.

   The service owns the workflow, so it is the right place to measure end-to-end processing time for the initial baseline. Use monotonic time (`System.nanoTime`) and return milliseconds in the response.

6. Handle business failures with an exception and controller advice.

   A small `BusinessException` plus a REST exception handler keeps failure responses consistent without adding resilience complexity.

## Risks / Trade-offs

- Simulated client behavior can become too artificial -> Keep rules simple and document them in tests.
- Persisting only successful orders hides failed attempts -> Accept for Phase 1 because the goal is a clean baseline, not auditability.
- Moving the base package touches generated files -> Keep the move small and update the existing smoke test package with it.
- Duration assertions can be flaky -> Tests should verify duration is present and non-negative, not exact timing.
