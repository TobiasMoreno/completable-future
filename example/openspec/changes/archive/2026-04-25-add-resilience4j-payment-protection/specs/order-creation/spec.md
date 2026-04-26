## ADDED Requirements

### Requirement: Protect payment processing with resilience policies
The system MUST protect payment processing with timeout, retry, circuit breaker, and bulkhead policies.

#### Scenario: Successful protected payment
- **WHEN** a valid order is created and payment succeeds within resilience limits
- **THEN** the order is persisted and notification is sent according to the existing order creation requirements

#### Scenario: Payment fallback prevents persistence
- **WHEN** payment fails, times out, is rejected by a bulkhead, or is blocked by an open circuit breaker
- **THEN** the system returns a business error and does not persist the order

#### Scenario: Payment timeout uses fallback
- **WHEN** the simulated payment dependency exceeds the configured timeout
- **THEN** the system returns a payment unavailable business error without persisting the order

#### Scenario: Payment business failure remains rejected
- **WHEN** the simulated payment dependency rejects a payment
- **THEN** the system returns a payment business error without persisting the order
