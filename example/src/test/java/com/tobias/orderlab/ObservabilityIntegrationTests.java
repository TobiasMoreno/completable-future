package com.tobias.orderlab;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.tobias.orderlab.order.OrderMetrics;
import com.tobias.orderlab.order.OrderRepository;
import com.tobias.orderlab.order.dto.CreateOrderRequest;
import com.tobias.orderlab.order.dto.OrderResponse;
import com.tobias.orderlab.shared.ApiErrorResponse;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.micrometer.core.instrument.MeterRegistry;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ObservabilityIntegrationTests {

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private MeterRegistry meterRegistry;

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
	void recordsOrderSuccessAndFailureMetrics() {
		ResponseEntity<OrderResponse> success = restTemplate.postForEntity(
				"/orders",
				new CreateOrderRequest(1L, 10L, 1),
				OrderResponse.class
		);
		ResponseEntity<ApiErrorResponse> failure = restTemplate.postForEntity(
				"/orders",
				new CreateOrderRequest(1L, 10L, 11),
				ApiErrorResponse.class
		);

		assertThat(success.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(failure.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
		assertThat(meterRegistry.find(OrderMetrics.CREATION_DURATION).timer()).isNotNull();
		assertThat(meterRegistry.find(OrderMetrics.CREATION_DURATION).timer().count()).isGreaterThanOrEqualTo(2);
		assertThat(meterRegistry.find(OrderMetrics.CREATION_SUCCESS).counter()).isNotNull();
		assertThat(meterRegistry.find(OrderMetrics.CREATION_SUCCESS).counter().count()).isGreaterThanOrEqualTo(1);
		assertThat(meterRegistry.find(OrderMetrics.CREATION_FAILURE).tag("code", "OUT_OF_STOCK").counter()).isNotNull();
		assertThat(meterRegistry.find(OrderMetrics.CREATION_FAILURE).tag("code", "OUT_OF_STOCK").counter().count())
				.isGreaterThanOrEqualTo(1);
	}

	@Test
	void exposesCustomMetricsThroughActuator() {
		restTemplate.postForEntity("/orders", new CreateOrderRequest(2L, 11L, 1), OrderResponse.class);

		ResponseEntity<String> successMetric = restTemplate.getForEntity(
				"/actuator/metrics/order.creation.success",
				String.class
		);
		ResponseEntity<String> executorMetric = restTemplate.getForEntity(
				"/actuator/metrics/order.executor.active",
				String.class
		);
		ResponseEntity<String> prometheus = restTemplate.getForEntity("/actuator/prometheus", String.class);

		assertThat(successMetric.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(successMetric.getBody()).contains(OrderMetrics.CREATION_SUCCESS);
		assertThat(executorMetric.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(executorMetric.getBody()).contains("order.executor.active");
		assertThat(prometheus.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(prometheus.getBody()).contains("order_creation_success");
	}
}
