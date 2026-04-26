## Why

The sequential baseline makes every external dependency latency additive, which is exactly the performance problem the lab is meant to expose.

This change introduces the first concurrency improvement by running independent prerequisite calls with `CompletableFuture`, while preserving the same public API and business behavior.

## What Changes

- Replace the fully sequential prerequisite section of order creation with `CompletableFuture`-based parallel execution.
- Run user lookup, stock validation, and pricing calculation concurrently because they do not depend on each other.
- Keep payment processing after user and pricing results are available.
- Keep persistence and notification after payment succeeds.
- Preserve existing business failure behavior: out-of-stock and payment failures still return business errors and do not persist an order.
- Add tests or assertions that show the async path is faster than the previous additive latency baseline.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-creation`: Order creation changes from a fully sequential dependency workflow to a partially parallel workflow for independent prerequisites.

## Impact

- Updates `OrderService` orchestration logic.
- Adds `CompletableFuture` usage without introducing a custom executor; executor tuning belongs to the next change.
- Keeps the existing `POST /orders` request and response contract.
- Keeps the existing simulated clients and deterministic business rules.
- Extends tests around processing duration and failure behavior.
