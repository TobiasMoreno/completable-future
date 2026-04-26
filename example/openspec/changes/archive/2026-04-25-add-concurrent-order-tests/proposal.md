## Why

The order flow now uses asynchronous execution, a configured executor, and payment resilience, but the test suite still exercises requests mostly one at a time.

This change adds concurrent integration tests so the lab can verify behavior under overlapping requests before adding observability.

## What Changes

- Add tests that submit multiple successful `POST /orders` requests concurrently.
- Verify all successful concurrent requests persist completed orders.
- Add a mixed concurrent scenario with successful orders and expected business failures.
- Verify failed concurrent requests do not persist orders.
- Keep production behavior unchanged unless tests reveal a real concurrency defect.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-creation`: Order creation is now verified under concurrent HTTP requests, including success and expected failure mixes.

## Impact

- Adds concurrent integration tests around the existing order API.
- Exercises current async clients, configured executor, payment resilience, and persistence under concurrent request load.
- Does not add new runtime dependencies or change public API contracts.
