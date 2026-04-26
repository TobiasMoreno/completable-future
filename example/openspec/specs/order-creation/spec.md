# order-creation Specification

## Purpose
Define the order creation API and processing workflow for the lab, including simulated dependencies, business failure handling, persistence, duration reporting, and the current concurrency behavior.
## Requirements
### Requirement: Create orders through HTTP
The system SHALL expose `POST /orders` to create an order from `userId`, `productId`, and `quantity`.

#### Scenario: Successful order creation
- **WHEN** a client submits a valid order request for an existing user, available stock, and a payable amount
- **THEN** the system returns a successful response containing the generated order id, user id, product id, quantity, total amount, status, and processing duration in milliseconds

#### Scenario: Invalid request body
- **WHEN** a client submits an order request with missing or invalid required fields
- **THEN** the system returns a validation error and does not create an order

### Requirement: Simulate external dependencies
The system SHALL provide in-process simulated clients for user lookup, stock validation, pricing calculation, payment processing, and notification sending.

#### Scenario: Dependency latency is visible
- **WHEN** a valid order is created
- **THEN** the reported processing duration includes the simulated latency of the dependency calls

### Requirement: Reject orders without enough stock
The system SHALL reject an order when the simulated stock client determines that the requested quantity is unavailable.

#### Scenario: Not enough stock
- **WHEN** a client submits an order request whose quantity exceeds the simulated stock availability
- **THEN** the system returns a business error and does not persist the order

### Requirement: Reject orders when payment fails
The system SHALL reject an order when the simulated payment client cannot process the payment.

#### Scenario: Payment failure
- **WHEN** a client submits an order request that triggers a simulated payment failure
- **THEN** the system returns a business error and does not persist the order

### Requirement: Persist successful orders
The system SHALL persist successfully created orders with user id, product id, quantity, total amount, and final status.

#### Scenario: Completed order is stored
- **WHEN** an order completes successfully
- **THEN** the order is stored with status `COMPLETED`

### Requirement: Parallelize independent order prerequisites
The system MUST execute user lookup, stock validation, and pricing calculation concurrently when creating an order.

#### Scenario: Independent prerequisites run in parallel
- **WHEN** a valid order is created
- **THEN** user lookup, stock validation, and pricing calculation are started without waiting for each other to complete

#### Scenario: Dependent steps remain ordered
- **WHEN** the prerequisite calls complete successfully
- **THEN** payment is processed before order persistence and notification is sent after the order is persisted

#### Scenario: Parallel path improves baseline duration
- **WHEN** a valid order is created with the simulated clients
- **THEN** the reported processing duration is less than the fully additive sequential dependency latency baseline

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

