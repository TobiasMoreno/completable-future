## ADDED Requirements

### Requirement: Verify order creation under concurrent requests
The system MUST be tested with multiple concurrent `POST /orders` requests.

#### Scenario: Concurrent successful requests
- **WHEN** multiple valid order requests are submitted concurrently
- **THEN** each request returns a successful completed order response and each order is persisted

#### Scenario: Concurrent mixed outcomes
- **WHEN** valid order requests and requests with expected business failures are submitted concurrently
- **THEN** valid orders are persisted and failed orders are not persisted

#### Scenario: Concurrent tests isolate resilience state
- **WHEN** concurrent order tests run
- **THEN** payment resilience state is reset so one test scenario does not affect another
