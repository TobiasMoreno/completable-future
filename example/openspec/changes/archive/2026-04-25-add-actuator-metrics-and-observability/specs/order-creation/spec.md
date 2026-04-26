## ADDED Requirements

### Requirement: Emit order creation observability signals
The system MUST emit logs and metrics for order creation duration, success, failure, and executor usage.

#### Scenario: Successful order metrics
- **WHEN** an order is created successfully
- **THEN** the system records an order creation duration metric and increments a successful order counter

#### Scenario: Failed order metrics
- **WHEN** an order fails because of a business error
- **THEN** the system records an order creation duration metric and increments a failed order counter tagged with the error code

#### Scenario: Executor usage metrics
- **WHEN** the application is running
- **THEN** the system exposes order processing executor metrics for active threads, pool size, queued tasks, and remaining queue capacity

#### Scenario: Actuator metrics exposure
- **WHEN** a client requests Actuator metrics
- **THEN** custom order metrics and executor metrics are visible through the configured Actuator metrics endpoints
