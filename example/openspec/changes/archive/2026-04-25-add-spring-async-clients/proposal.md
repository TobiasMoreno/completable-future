## Why

The lab currently manages asynchronous prerequisite execution directly from `OrderService` with `CompletableFuture.supplyAsync`. The README's next phase is to move that asynchronous boundary into Spring-managed `@Async` methods.

This change demonstrates Spring Boot async execution while preserving the same order creation behavior and the configured executor from the previous phase.

## What Changes

- Enable Spring async method execution.
- Add Spring-managed async client methods for user lookup, stock validation, and pricing calculation.
- Route async client methods through the existing `orderProcessingExecutor`.
- Update `OrderService` to orchestrate futures returned by async clients instead of creating futures directly.
- Preserve payment, persistence, notification, duration reporting, and error semantics.
- Add tests that verify async client methods run through the configured executor.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-creation`: Parallel order prerequisites are now provided by Spring `@Async` client methods backed by the configured order processing executor.

## Impact

- Updates async configuration.
- Adds an async wrapper/facade around simulated dependency clients.
- Simplifies `OrderService` by removing direct `CompletableFuture.supplyAsync` calls.
- Keeps the public `POST /orders` API and existing persistence model unchanged.
