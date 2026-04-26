## Context

The order lab already includes Spring Boot Actuator and Micrometer dependencies. Current behavior returns processing time in the API response, but runtime observability is limited: there are no custom metrics for order outcomes and no explicit executor gauges.

This phase adds practical observability without changing the order API. It uses Spring Boot's existing Actuator/Micrometer stack and keeps metrics names stable enough for tests and later dashboards.

## Goals / Non-Goals

**Goals:**

- Emit structured logs around order creation start, success, and business failure.
- Record order creation duration with a Micrometer timer.
- Count successful and failed order creations.
- Expose executor usage gauges for active threads, pool size, queued tasks, and remaining queue capacity.
- Expose `/actuator/metrics` and `/actuator/prometheus`.
- Add tests that verify metrics are registered and visible through Actuator.

**Non-Goals:**

- No external Prometheus server, Grafana dashboard, or tracing backend.
- No distributed tracing or correlation-id propagation.
- No JSON logging dependency.
- No alert rules.
- No changes to order response fields or persistence schema.

## Decisions

1. Use Micrometer directly for custom application metrics.

   Direct Micrometer registration keeps the lab framework-native and avoids adding dependencies. It also makes metric names and tags explicit for learning.

2. Add an `OrderMetrics` component.

   Centralizing metrics avoids scattering meter names through the service. The order service calls semantic methods such as `recordSuccess` and `recordFailure`.

3. Use bounded, low-cardinality tags.

   Success metrics use no dynamic tags. Failure metrics use known business error codes. This avoids unbounded metric cardinality.

4. Bind executor gauges in the executor configuration.

   The thread-pool object is created in configuration, so this is the right place to expose active count, pool size, queue size, and queue remaining capacity.

5. Use key-value style log messages.

   This provides structured logs without adding a JSON encoder. The logs remain readable locally and parsable enough for later log tooling.

## Risks / Trade-offs

- Metric names become part of the lab contract -> Keep names concise and document them in tests.
- Key-value logs are less strict than JSON logs -> Accept for this phase to avoid adding logging dependencies.
- Executor gauges depend on `ThreadPoolTaskExecutor` internals -> The code already owns that executor type, so the trade-off is acceptable.
