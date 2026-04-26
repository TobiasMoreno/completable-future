## 1. Application Structure

- [x] 1.1 Move the Spring Boot application class and smoke test to the `com.tobias.orderlab` base package.
- [x] 1.2 Create the `order`, `order.dto`, `clients`, and `shared` package structure.
- [x] 1.3 Configure local H2/JPA defaults needed to run and test the baseline.

## 2. Order Domain

- [x] 2.1 Create the `Order` JPA entity with user id, product id, quantity, total amount, and status fields.
- [x] 2.2 Create the `OrderStatus` enum with the completed status required by the baseline.
- [x] 2.3 Create the Spring Data `OrderRepository`.
- [x] 2.4 Create request and response DTOs for `POST /orders`.

## 3. Simulated Dependencies

- [x] 3.1 Add `SleepUtils` to simulate latency consistently.
- [x] 3.2 Add `UserClient`, `StockClient`, `PricingClient`, `PaymentClient`, and `NotificationClient` as Spring components.
- [x] 3.3 Add deterministic business rules for successful calls, lack of stock, and payment failure.

## 4. Sequential Order Flow

- [x] 4.1 Add `BusinessException` and REST error handling for business failures and validation errors.
- [x] 4.2 Implement `OrderService` so it executes user lookup, stock validation, pricing, payment, persistence, and notification sequentially.
- [x] 4.3 Measure end-to-end processing time in the service and include it in the order response.
- [x] 4.4 Add `OrderController` with `POST /orders` request validation.

## 5. Verification

- [x] 5.1 Add tests for successful order creation and persistence.
- [x] 5.2 Add tests for lack of stock and payment failure without persistence.
- [x] 5.3 Add a test or assertion that the response includes a non-negative processing duration.
- [x] 5.4 Run the Maven test suite and fix any failures.
