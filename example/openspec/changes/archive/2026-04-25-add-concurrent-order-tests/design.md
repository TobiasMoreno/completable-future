## Context

Order creation now includes concurrent prerequisite execution, Spring `@Async`, a configured executor, and Resilience4j payment protection. Existing tests validate individual scenarios, but they do not prove behavior when multiple HTTP requests overlap.

This phase adds integration tests that exercise the full HTTP boundary concurrently. The intent is to catch race conditions, shared-state leaks, persistence issues, and resilience-state contamination before adding observability.

## Goals / Non-Goals

**Goals:**

- Submit multiple successful order requests concurrently through `POST /orders`.
- Verify each successful response has an id, completed status, and processing duration.
- Verify the database contains the expected number of completed orders after concurrent success.
- Submit mixed concurrent requests where some succeed and some fail with known business errors.
- Verify failed concurrent requests do not persist orders.

**Non-Goals:**

- No benchmark-grade performance testing.
- No load testing or stress testing with hundreds of requests.
- No production code changes unless a test exposes an actual defect.
- No new runtime dependencies.
- No testing of external systems.

## Decisions

1. Use `SpringBootTest` with `RANDOM_PORT` and `TestRestTemplate`.

   This keeps tests aligned with existing integration coverage and exercises the real HTTP stack, controller validation, service orchestration, async clients, payment resilience, and JPA persistence.

2. Use JDK `ExecutorService` in tests.

   The test driver should be independent from the application's order executor. A local fixed pool can submit overlapping HTTP requests without adding dependencies.

3. Keep request counts modest.

   Four to six concurrent requests are enough to exercise overlap while keeping the Maven suite reliable on a development machine.

4. Reset payment circuit breaker state before each concurrent test.

   Resilience4j state is intentionally stateful. Tests should reset the circuit breaker to avoid one scenario influencing another.

5. Assert outcomes, not exact timing.

   Concurrent tests should verify correctness and broad duration behavior. Exact latency measurements are too environment-dependent for unit or integration test stability.

## Risks / Trade-offs

- Concurrent timing can be flaky on slow machines -> Keep concurrency modest and avoid exact duration thresholds.
- Resilience circuit breaker state can affect later tests -> Reset the payment circuit breaker before each test.
- H2 behavior differs from PostgreSQL under heavy concurrency -> Accept for this lab phase; the goal is application-level concurrency coverage.
