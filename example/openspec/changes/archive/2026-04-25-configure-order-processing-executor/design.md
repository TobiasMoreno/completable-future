## Context

The order creation flow currently uses `CompletableFuture.supplyAsync` without an executor argument. That means prerequisite work runs on Java's common fork-join pool. This is useful for the first async step, but it does not teach how backend systems control concurrent resource usage.

This phase introduces a named executor for order prerequisite calls while keeping the same dependency graph from the previous change: user, stock, and pricing run concurrently; payment, persistence, and notification remain ordered.

## Goals / Non-Goals

**Goals:**

- Create an application-managed executor for order prerequisite work.
- Make executor sizing configurable from application properties.
- Route all order prerequisite `CompletableFuture` work through the configured executor.
- Preserve current functional behavior and HTTP contracts.
- Add tests that verify executor configuration and existing order behavior.

**Non-Goals:**

- No Spring `@Async`; that belongs to the next change.
- No Resilience4j bulkheads or rate limiting.
- No dynamic runtime resizing.
- No separate executors per simulated client.
- No changes to persistence model or response shape.

## Decisions

1. Use `ThreadPoolTaskExecutor` as a Spring bean.

   It integrates cleanly with Spring lifecycle management, exposes useful runtime properties for tests, and can later be reused by Spring `@Async` if the next phase chooses to do so.

2. Name the bean `orderProcessingExecutor`.

   A named bean avoids ambiguity as the application grows and makes the injection point in `OrderService` explicit.

3. Bind settings with `@ConfigurationProperties`.

   Pool settings belong in configuration, not hardcoded service logic. Defaults keep the app runnable without extra setup.

4. Keep the queue small and bounded by default.

   This phase is about resource control. A bounded queue makes saturation behavior explicit, even though full saturation testing is left for later concurrent testing phases.

5. Continue using `CompletableFuture`.

   The implementation should only add executor control to the current async style. Changing to `@Async` would blur the boundary with the next README phase.

## Risks / Trade-offs

- A too-small pool can increase latency under load -> Provide configurable defaults and cover the bean configuration in tests.
- A bounded queue can reject work under bursts -> Accept as an intentional resource-control behavior; detailed saturation handling belongs to later testing/resilience phases.
- Reusing this executor for future `@Async` may need naming cleanup -> Keep the bean name stable and explicit.
