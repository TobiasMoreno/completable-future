## Why

The payment step is the first downstream dependency in the order flow whose failure should be isolated from persistence and notification. It is the right place to introduce resilience patterns before broadening them to other clients.

This change protects payment processing with Resilience4j timeout, retry, circuit breaker, and bulkhead behavior while keeping order creation's public API stable.

## What Changes

- Add a protected payment service around the simulated payment client.
- Apply Resilience4j retry, circuit breaker, time limiter, and bulkhead policies to payment processing.
- Add fallback behavior that converts unavailable, timed out, or rejected payment calls into a business error.
- Keep orders unpersisted when payment protection rejects or fails the payment.
- Add configuration for the payment resilience policies.
- Add tests for normal payment, simulated payment failure, and timeout fallback.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-creation`: Payment processing is now protected by Resilience4j and rejects failed or unavailable payment attempts through fallback business errors.

## Impact

- Adds payment resilience orchestration between `OrderService` and `PaymentClient`.
- Adds Resilience4j configuration under `application.properties`.
- Extends tests around payment failure modes.
- Preserves existing request/response DTOs and order persistence model.
