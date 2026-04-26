## Context

Order creation currently calls the simulated `PaymentClient` after asynchronous prerequisites complete. The payment call is blocking, deterministic, and unprotected: a slow or failing payment dependency directly delays or fails the order request.

Resilience4j is already available in the project dependencies. This phase introduces resilience around payment only, keeping the scope narrow and preserving existing order behavior for successful requests and business failures.

## Goals / Non-Goals

**Goals:**

- Protect payment processing with Resilience4j retry, circuit breaker, time limiter, and bulkhead policies.
- Keep successful payment behavior unchanged.
- Convert payment outage, timeout, and rejected calls into business errors.
- Prevent order persistence and notification when payment fails or fallback is used.
- Add deterministic tests for payment failure and timeout fallback.

**Non-Goals:**

- No resilience protection for user, stock, pricing, or notification clients.
- No external payment provider integration.
- No compensation, pending orders, or failed order persistence.
- No metrics dashboards beyond Resilience4j's configured integration.
- No rate limiting.

## Decisions

1. Add a `PaymentService` between `OrderService` and `PaymentClient`.

   Keeping resilience annotations out of the low-level simulated client makes the boundary explicit: the client models a dependency, while the service models protection around that dependency.

2. Return `CompletableFuture<Payment>` from protected payment processing.

   Resilience4j time limiter support is designed for future-like return values. The order service can still wait for payment before persistence, so the business ordering remains unchanged.

3. Reuse `orderProcessingExecutor` for the protected payment task.

   This keeps thread usage controlled by application configuration. Bulkhead configuration adds a second guard around concurrent payment access.

4. Use fallback to fail closed.

   The system should not persist an order when payment is unavailable or too slow. The fallback returns a failed future with `BusinessException`, which keeps REST error handling consistent.

5. Preserve explicit payment business failures where possible.

   A deterministic payment rejection, such as the existing simulated `PAYMENT_FAILED` case, remains a business error. Infrastructure failures such as timeout, bulkhead rejection, or circuit breaker open use `PAYMENT_UNAVAILABLE`.

## Risks / Trade-offs

- Timeouts can leave underlying blocking work running briefly -> The fallback returns quickly, and the executor bounds concurrent work; true cancellation of blocking calls is out of scope for this lab.
- Retry can increase load on an unhealthy dependency -> Use low retry counts and combine it with circuit breaker and bulkhead settings.
- Annotation order can be non-obvious -> Keep all resilience annotations on one protected method and validate behavior through integration tests.
