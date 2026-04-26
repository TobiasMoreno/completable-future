package com.tobias.orderlab;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.tobias.orderlab.order.Order;
import com.tobias.orderlab.order.OrderRepository;
import com.tobias.orderlab.order.OrderStatus;
import com.tobias.orderlab.order.dto.CreateOrderRequest;
import com.tobias.orderlab.order.dto.OrderResponse;
import com.tobias.orderlab.shared.ApiErrorResponse;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderControllerIntegrationTests {

	private static final long SEQUENTIAL_ADDITIVE_LATENCY_MILLIS = 800;

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private CircuitBreakerRegistry circuitBreakerRegistry;

	@BeforeEach
	void setUp() {
		circuitBreakerRegistry.circuitBreaker("paymentService").reset();
		orderRepository.deleteAll();
	}

	@Test
	void createsOrderAndPersistsIt() {
		CreateOrderRequest request = new CreateOrderRequest(1L, 10L, 2);

		ResponseEntity<OrderResponse> response = restTemplate.postForEntity("/orders", request, OrderResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(response.getBody()).isNotNull();

		OrderResponse body = response.getBody();
		assertThat(body.orderId()).isNotNull();
		assertThat(body.userId()).isEqualTo(1L);
		assertThat(body.productId()).isEqualTo(10L);
		assertThat(body.quantity()).isEqualTo(2);
		assertThat(body.totalAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
		assertThat(body.status()).isEqualTo(OrderStatus.COMPLETED);
		assertThat(body.processingTimeMillis()).isGreaterThanOrEqualTo(0L);
		assertThat(body.processingTimeMillis()).isLessThan(SEQUENTIAL_ADDITIVE_LATENCY_MILLIS);

		Order savedOrder = orderRepository.findById(body.orderId()).orElseThrow();
		assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.COMPLETED);
		assertThat(savedOrder.getTotalAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
		assertThat(orderRepository.count()).isEqualTo(1);
	}

	@Test
	void rejectsOrderWhenStockIsNotEnough() {
		CreateOrderRequest request = new CreateOrderRequest(1L, 10L, 11);

		ResponseEntity<ApiErrorResponse> response = restTemplate.postForEntity(
				"/orders",
				request,
				ApiErrorResponse.class
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().code()).isEqualTo("OUT_OF_STOCK");
		assertThat(orderRepository.count()).isZero();
	}

	@Test
	void rejectsOrderWhenPaymentFails() {
		CreateOrderRequest request = new CreateOrderRequest(1L, 13L, 1);

		ResponseEntity<ApiErrorResponse> response = restTemplate.postForEntity(
				"/orders",
				request,
				ApiErrorResponse.class
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().code()).isEqualTo("PAYMENT_FAILED");
		assertThat(orderRepository.count()).isZero();
	}

	@Test
	void rejectsOrderWhenPaymentTimesOut() {
		CreateOrderRequest request = new CreateOrderRequest(1L, 77L, 1);

		ResponseEntity<ApiErrorResponse> response = restTemplate.postForEntity(
				"/orders",
				request,
				ApiErrorResponse.class
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().code()).isEqualTo("PAYMENT_UNAVAILABLE");
		assertThat(orderRepository.count()).isZero();
	}

	@Test
	void rejectsInvalidRequest() {
		CreateOrderRequest request = new CreateOrderRequest(null, 10L, 1);

		ResponseEntity<ApiErrorResponse> response = restTemplate.postForEntity(
				"/orders",
				request,
				ApiErrorResponse.class
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().code()).isEqualTo("VALIDATION_ERROR");
		assertThat(orderRepository.count()).isZero();
	}
}
