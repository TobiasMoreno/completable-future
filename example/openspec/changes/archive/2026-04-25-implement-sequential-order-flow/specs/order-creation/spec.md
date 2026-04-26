## ADDED Requirements

### Requirement: Create orders through HTTP
The system SHALL expose `POST /orders` to create an order from `userId`, `productId`, and `quantity`.

#### Scenario: Successful order creation
- **WHEN** a client submits a valid order request for an existing user, available stock, and a payable amount
- **THEN** the system returns a successful response containing the generated order id, user id, product id, quantity, total amount, status, and processing duration in milliseconds

#### Scenario: Invalid request body
- **WHEN** a client submits an order request with missing or invalid required fields
- **THEN** the system returns a validation error and does not create an order

### Requirement: Execute the initial workflow sequentially
The system MUST process the initial order workflow in a sequential order: consult user, validate stock, calculate price, process payment, save order, and send notification.

#### Scenario: Sequential dependency execution
- **WHEN** a valid order is created
- **THEN** each dependency step completes before the next dependency step starts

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
