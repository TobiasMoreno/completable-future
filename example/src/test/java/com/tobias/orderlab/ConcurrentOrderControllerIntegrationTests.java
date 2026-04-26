package com.tobias.orderlab;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.tobias.orderlab.order.OrderRepository;
import com.tobias.orderlab.order.OrderStatus;
import com.tobias.orderlab.order.dto.CreateOrderRequest;
import com.tobias.orderlab.order.dto.OrderResponse;
import com.tobias.orderlab.shared.ApiErrorResponse;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConcurrentOrderControllerIntegrationTests {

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
	void createsMultipleOrdersConcurrently() throws Exception {
		List<CreateOrderRequest> requests = List.of(
				new CreateOrderRequest(1L, 10L, 1),
				new CreateOrderRequest(2L, 11L, 1),
				new CreateOrderRequest(3L, 12L, 1),
				new CreateOrderRequest(4L, 14L, 1)
		);

		List<ResponseEntity<OrderResponse>> responses = postConcurrently(requests, OrderResponse.class);

		assertThat(responses).hasSize(requests.size());
		assertThat(responses)
				.allSatisfy(response -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED));
		assertThat(responses)
				.extracting(ResponseEntity::getBody)
				.allSatisfy(body -> {
					assertThat(body).isNotNull();
					assertThat(body.orderId()).isNotNull();
					assertThat(body.status()).isEqualTo(OrderStatus.COMPLETED);
					assertThat(body.processingTimeMillis()).isGreaterThanOrEqualTo(0L);
				});

		assertThat(orderRepository.count()).isEqualTo(requests.size());
		assertThat(orderRepository.findAll())
				.allSatisfy(order -> assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED));
	}

	@Test
	void persistsOnlyValidOrdersWhenConcurrentRequestsHaveMixedOutcomes() throws Exception {
		List<Callable<ResponseEntity<?>>> tasks = List.of(
				() -> postOrder(new CreateOrderRequest(1L, 10L, 1), OrderResponse.class),
				() -> postOrder(new CreateOrderRequest(2L, 11L, 1), OrderResponse.class),
				() -> postOrder(new CreateOrderRequest(3L, 12L, 11), ApiErrorResponse.class),
				() -> postOrder(new CreateOrderRequest(4L, 13L, 1), ApiErrorResponse.class)
		);

		List<ResponseEntity<?>> responses = runConcurrently(tasks);

		assertThat(responses)
				.filteredOn(response -> response.getStatusCode().equals(HttpStatus.CREATED))
				.hasSize(2);
		assertThat(responses)
				.filteredOn(response -> response.getStatusCode().equals(HttpStatus.UNPROCESSABLE_ENTITY))
				.hasSize(2);
		assertThat(errorCodes(responses)).containsExactlyInAnyOrder("OUT_OF_STOCK", "PAYMENT_FAILED");
		assertThat(orderRepository.count()).isEqualTo(2);
	}

	private <T> List<ResponseEntity<T>> postConcurrently(
			List<CreateOrderRequest> requests,
			Class<T> responseType
	) throws InterruptedException, ExecutionException {
		List<Callable<ResponseEntity<T>>> tasks = requests.stream()
				.<Callable<ResponseEntity<T>>>map(request -> () -> postOrder(request, responseType))
				.toList();

		return runConcurrently(tasks);
	}

	private <T> ResponseEntity<T> postOrder(CreateOrderRequest request, Class<T> responseType) {
		return restTemplate.postForEntity("/orders", request, responseType);
	}

	private <T> List<T> runConcurrently(List<Callable<T>> tasks) throws InterruptedException, ExecutionException {
		ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
		try {
			List<Future<T>> futures = executor.invokeAll(tasks);
			return futures.stream()
					.map(this::get)
					.toList();
		}
		finally {
			executor.shutdownNow();
		}
	}

	private <T> T get(Future<T> future) {
		try {
			return future.get();
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while waiting for concurrent test request", exception);
		}
		catch (ExecutionException exception) {
			throw new IllegalStateException("Concurrent test request failed", exception);
		}
	}

	private List<String> errorCodes(List<ResponseEntity<?>> responses) {
		return responses.stream()
				.map(ResponseEntity::getBody)
				.filter(ApiErrorResponse.class::isInstance)
				.map(ApiErrorResponse.class::cast)
				.map(ApiErrorResponse::code)
				.toList();
	}
}
