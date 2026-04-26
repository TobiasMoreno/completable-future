## 1. OpenSpec Context

- [x] 1.1 Read the current `order-creation` spec and the Phase 4 proposal, design, and delta spec.
- [x] 1.2 Confirm this phase uses Spring `@Async` without adding resilience behavior.

## 2. Async Configuration

- [x] 2.1 Enable Spring async method execution in the existing executor configuration.
- [x] 2.2 Keep `orderProcessingExecutor` as the configured executor for order async work.

## 3. Async Clients

- [x] 3.1 Add a separate Spring bean with async methods for user lookup, stock validation, and pricing calculation.
- [x] 3.2 Annotate async methods with `@Async("orderProcessingExecutor")`.
- [x] 3.3 Return `CompletableFuture` results from the async client methods.

## 4. Order Flow Integration

- [x] 4.1 Update `OrderService` to depend on the async client bean instead of directly submitting futures.
- [x] 4.2 Keep `CompletableFuture.allOf` orchestration and exception unwrapping in `OrderService`.
- [x] 4.3 Keep payment, persistence, notification, duration reporting, and business error behavior unchanged.

## 5. Verification

- [x] 5.1 Add tests proving async client methods run on `orderProcessingExecutor` threads.
- [x] 5.2 Keep existing order creation, business failure, validation, executor, and performance tests passing.
- [x] 5.3 Run the Maven test suite and fix any failures.
