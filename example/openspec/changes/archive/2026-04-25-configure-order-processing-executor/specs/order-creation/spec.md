## ADDED Requirements

### Requirement: Use a configured executor for order prerequisites
The system MUST execute parallel order prerequisite calls on an application-managed executor instead of Java's default common pool.

#### Scenario: Prerequisites use the order executor
- **WHEN** a valid order is created
- **THEN** user lookup, stock validation, and pricing calculation run through the configured order processing executor

#### Scenario: Executor settings are configurable
- **WHEN** the application starts
- **THEN** the order processing executor uses configured pool sizing, queue capacity, and thread name prefix values

#### Scenario: Order behavior remains unchanged
- **WHEN** order creation succeeds or fails due to existing business rules
- **THEN** the response behavior and persistence behavior remain consistent with the existing order creation requirements
