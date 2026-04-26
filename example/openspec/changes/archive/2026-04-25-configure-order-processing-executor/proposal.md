## Why

The current `CompletableFuture` implementation uses Java's default common pool, which makes concurrency behavior implicit and harder to reason about under load.

This change introduces an application-owned executor for order prerequisite work so the lab can demonstrate controlled thread usage before moving to Spring `@Async`.

## What Changes

- Add a configurable executor dedicated to order processing prerequisite tasks.
- Route `CompletableFuture.supplyAsync` calls through that executor instead of the default common pool.
- Expose pool settings through application configuration.
- Preserve the existing `POST /orders` API contract and business behavior.
- Add verification that the configured executor is present and used for order prerequisite execution.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-creation`: Order prerequisite parallelization changes from implicit common-pool execution to an explicit application-managed executor.

## Impact

- Adds a configuration package for order processing executor setup.
- Updates `OrderService` to inject and use the configured executor.
- Adds configuration properties for pool sizing and thread naming.
- Extends tests around executor configuration while keeping existing order workflow tests passing.
