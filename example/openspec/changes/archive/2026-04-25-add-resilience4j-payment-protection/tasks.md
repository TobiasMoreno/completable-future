## 1. OpenSpec Context

- [x] 1.1 Read the current `order-creation` spec and the Phase 5 proposal, design, and delta spec.
- [x] 1.2 Confirm this phase protects only payment processing.

## 2. Payment Resilience Configuration

- [x] 2.1 Add Resilience4j circuit breaker settings for payment processing.
- [x] 2.2 Add Resilience4j retry settings for payment processing.
- [x] 2.3 Add Resilience4j time limiter settings for payment processing.
- [x] 2.4 Add Resilience4j bulkhead settings for payment processing.

## 3. Protected Payment Flow

- [x] 3.1 Add a Spring service that wraps `PaymentClient` with Resilience4j annotations.
- [x] 3.2 Make protected payment processing return `CompletableFuture<Payment>`.
- [x] 3.3 Reuse `orderProcessingExecutor` for protected payment execution.
- [x] 3.4 Add fallback behavior that returns business errors and prevents order persistence.

## 4. Order Flow Integration

- [x] 4.1 Update `OrderService` to call the protected payment service.
- [x] 4.2 Keep payment completion before order persistence and notification.
- [x] 4.3 Preserve existing order response shape and business error handling.

## 5. Verification

- [x] 5.1 Add or update tests for successful payment through the protected service.
- [x] 5.2 Add or update tests for deterministic payment failure without persistence.
- [x] 5.3 Add a test for payment timeout fallback without persistence.
- [x] 5.4 Run the Maven test suite and fix any failures.
