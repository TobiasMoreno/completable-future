## Context

The order lab now has a sequential baseline where user lookup, stock validation, pricing, payment, persistence, and notification run one after another. The simulated client latencies make the total response time approximately the sum of every dependency.

Phase 2 should introduce concurrency only where the dependency graph allows it. User lookup, stock validation, and pricing calculation are independent. Payment depends on user and pricing. Persistence depends on successful payment. Notification depends on a saved order.

## Goals / Non-Goals

**Goals:**

- Run user lookup, stock validation, and pricing calculation concurrently using `CompletableFuture`.
- Preserve the current `POST /orders` API contract.
- Preserve business error semantics and avoid persisting failed orders.
- Keep the implementation easy to compare with the sequential baseline.
- Add tests that verify the existing behavior still works and that response time is no longer fully additive.

**Non-Goals:**

- No custom `ExecutorService`; that belongs to the next OpenSpec change.
- No Spring `@Async`.
- No Resilience4j timeout, retry, circuit breaker, or bulkhead behavior.
- No real external service calls.
- No changes to order persistence fields or response shape.

## Decisions

1. Use `CompletableFuture.supplyAsync` without passing a custom executor.

   This keeps Phase 2 focused on the mechanics of `CompletableFuture`. The default common pool is acceptable for this learning step because Phase 3 is dedicated to explicitly controlling thread usage.

2. Parallelize only independent prerequisite calls.

   The service will start futures for user lookup, stock validation, and pricing calculation. It will wait for all three before processing payment. This preserves correctness while reducing elapsed time.

3. Keep payment, persistence, and notification ordered.

   Payment requires user and total amount. Persistence requires successful payment. Notification requires the saved order id. Running these steps concurrently would either be incorrect or premature.

4. Unwrap `CompletionException` and rethrow domain exceptions.

   Client failures inside futures are wrapped by `CompletableFuture`. The service should convert wrapped `BusinessException` instances back to the original exception type so the existing REST handler keeps returning business errors.

5. Verify performance with a broad threshold, not exact timing.

   The simulated sequential baseline is approximately 800 ms. The parallel prerequisite path should be closer to payment plus the slowest prerequisite and notification. Tests should assert a conservative upper bound to avoid timing flakiness.

## Risks / Trade-offs

- The common pool is not production-safe for controlled backend workloads -> Accept for Phase 2 and replace with a configured executor in Phase 3.
- Work may continue briefly after one parallel branch fails -> Accept for this lab stage because there is no cancellation or external side effect in prerequisite clients.
- Timing tests can be flaky on slow machines -> Use a conservative threshold and keep functional assertions as the primary guard.
