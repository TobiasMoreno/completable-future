## Context

The current order creation flow already runs independent prerequisites concurrently and routes them through the configured `orderProcessingExecutor`. The async boundary is still manually created inside `OrderService` with direct `CompletableFuture.supplyAsync` calls.

This phase moves async execution into Spring-managed methods using `@Async`, which matches the README's next learning step and prepares the codebase for later resilience and observability work.

## Goals / Non-Goals

**Goals:**

- Enable Spring async method execution.
- Provide async methods for user lookup, stock validation, and pricing calculation.
- Reuse the existing `orderProcessingExecutor` through `@Async("orderProcessingExecutor")`.
- Keep the order service responsible for orchestration, not low-level task submission.
- Preserve current API, persistence, timing, and business error behavior.

**Non-Goals:**

- No Resilience4j annotations or fallback behavior.
- No async payment processing unless required by current dependency ordering.
- No new executor bean.
- No migration to reactive APIs.
- No changes to DTOs or database schema.

## Decisions

1. Put `@Async` methods on a separate Spring bean.

   Spring async behavior is applied through proxies. Calling an `@Async` method from the same bean would bypass the proxy and run synchronously. A dedicated `AsyncOrderClient` bean avoids that trap.

2. Return `CompletableFuture<T>` from async client methods.

   This keeps `OrderService` orchestration close to the previous phase while letting Spring own task submission.

3. Use `@Async("orderProcessingExecutor")`.

   The previous phase introduced a configured executor. Reusing it keeps thread control explicit and avoids falling back to Spring's default async executor.

4. Keep underlying simulated clients synchronous.

   The existing clients model external blocking calls. The async wrapper demonstrates how Spring can run those blocking calls off the request thread without rewriting the clients.

5. Keep exception unwrapping in `OrderService`.

   Failures from async methods still reach the service through `CompletableFuture` completion. Keeping unwrapping centralized preserves the existing REST error behavior.

## Risks / Trade-offs

- Misplacing `@Async` on `OrderService` could silently run synchronously -> Use a separate bean and cover executor thread names in tests.
- Async tests can become timing-sensitive -> Verify thread naming and preserve broad duration assertions instead of exact timings.
- `@Async` still uses blocking work underneath -> Accept for this phase; the lab is focused on async execution models, not non-blocking I/O.
