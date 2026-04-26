## ADDED Requirements

### Requirement: Use Spring async clients for order prerequisites
The system MUST execute parallel order prerequisite calls through Spring-managed `@Async` client methods backed by the configured order processing executor.

#### Scenario: Async client methods run prerequisites
- **WHEN** a valid order is created
- **THEN** user lookup, stock validation, and pricing calculation are invoked through Spring `@Async` methods

#### Scenario: Async clients use configured executor
- **WHEN** Spring executes order prerequisite async methods
- **THEN** those methods run on threads from the configured order processing executor

#### Scenario: Order service keeps orchestration behavior
- **WHEN** prerequisite futures complete successfully
- **THEN** payment, persistence, notification, and response creation follow the existing order creation requirements
