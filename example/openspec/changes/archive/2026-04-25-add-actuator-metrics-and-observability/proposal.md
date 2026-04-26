## Why

The lab now has concurrent execution and payment resilience, but it does not expose enough runtime signals to understand response times, errors, and executor behavior.

This change adds observability so the final README phase can answer how the order flow behaves under real requests and concurrent work.

## What Changes

- Add structured application logs around order creation start, success, and failure.
- Add Micrometer metrics for order creation duration, successful orders, and failed orders.
- Add executor gauges for active threads, current pool size, queued tasks, and remaining queue capacity.
- Expose Actuator metrics and Prometheus endpoints.
- Add tests proving custom metrics are registered after order requests.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-creation`: Order creation now emits logs and Micrometer metrics for request duration, success, failure, and executor usage.

## Impact

- Adds an observability component for order metrics.
- Updates order service logging and metric recording.
- Updates executor configuration to bind thread-pool gauges.
- Extends Actuator endpoint exposure.
- Adds integration tests for observability endpoints and metric registration.
