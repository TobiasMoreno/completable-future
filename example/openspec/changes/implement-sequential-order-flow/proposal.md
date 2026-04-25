## Why

The project currently has only a Spring Boot skeleton, while the README defines an order-processing lab that needs a working baseline before adding concurrency, async execution, resilience, and observability.

This change establishes the first functional version: a sequential order creation flow that is intentionally simple, measurable, and suitable for later comparison against `CompletableFuture` and thread-pool based implementations.

## What Changes

- Add a `POST /orders` endpoint that accepts `userId`, `productId`, and `quantity`.
- Add the order domain model, status enum, DTOs, repository, service, and controller.
- Add simulated external clients for user lookup, stock validation, pricing, payment, and notification.
- Execute the initial order workflow sequentially in the service layer.
- Persist successful orders to the configured database.
- Return a response containing order data and total processing time.
- Add focused tests for the successful path and expected business failures.

## Capabilities

### New Capabilities

- `order-creation`: Covers the initial HTTP order creation API, sequential dependency orchestration, order persistence, business failure handling, and basic duration reporting.

### Modified Capabilities

None.

## Impact

- Adds new application packages under the order-processing domain.
- Introduces H2-backed persistence through the existing Spring Data JPA dependency.
- Adds simulated clients instead of real network dependencies.
- Establishes the baseline behavior future OpenSpec changes will modify when adding `CompletableFuture`, custom executors, Spring `@Async`, resilience, concurrent tests, and metrics.
