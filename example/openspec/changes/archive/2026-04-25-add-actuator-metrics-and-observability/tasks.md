## 1. OpenSpec Context

- [x] 1.1 Read the current `order-creation` spec and the Phase 7 proposal, design, and delta spec.
- [x] 1.2 Confirm this phase adds observability without changing the order API contract.

## 2. Actuator Exposure

- [x] 2.1 Expose the Prometheus Actuator endpoint in application configuration.
- [x] 2.2 Keep health, info, and metrics endpoints exposed.

## 3. Order Metrics and Logs

- [x] 3.1 Add an `OrderMetrics` component with duration, success, and failure meters.
- [x] 3.2 Add structured logs for order start, success, and business failure.
- [x] 3.3 Record success and failure metrics from `OrderService`.

## 4. Executor Metrics

- [x] 4.1 Bind active thread count, pool size, queued tasks, and remaining queue capacity gauges for `orderProcessingExecutor`.
- [x] 4.2 Keep executor configuration behavior unchanged.

## 5. Verification

- [x] 5.1 Add tests that verify custom order metrics are registered after successful and failed requests.
- [x] 5.2 Add tests that verify executor gauges are registered.
- [x] 5.3 Add tests that verify Actuator metrics endpoints expose custom metrics.
- [x] 5.4 Run the Maven test suite and fix any failures.
- [x] 5.5 Validate the OpenSpec change.
