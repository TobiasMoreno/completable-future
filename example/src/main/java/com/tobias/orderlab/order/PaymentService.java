package com.tobias.orderlab.order;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.tobias.orderlab.clients.PaymentClient;
import com.tobias.orderlab.clients.PaymentClient.Payment;
import com.tobias.orderlab.shared.BusinessException;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;

@Service
public class PaymentService {

	private final PaymentClient paymentClient;
	private final Executor orderProcessingExecutor;

	public PaymentService(
			PaymentClient paymentClient,
			@Qualifier("orderProcessingExecutor") Executor orderProcessingExecutor
	) {
		this.paymentClient = paymentClient;
		this.orderProcessingExecutor = orderProcessingExecutor;
	}

	@CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
	@Retry(name = "paymentService")
	@TimeLimiter(name = "paymentService")
	@Bulkhead(name = "paymentService", fallbackMethod = "paymentFallback")
	public CompletableFuture<Payment> processPaymentAsync(Long userId, Long productId, BigDecimal amount) {
		return CompletableFuture.supplyAsync(
				() -> paymentClient.processPayment(userId, productId, amount),
				orderProcessingExecutor
		);
	}

	CompletableFuture<Payment> paymentFallback(Long userId, Long productId, BigDecimal amount, Throwable cause) {
		BusinessException businessException = findBusinessException(cause);
		if (businessException != null) {
			return CompletableFuture.failedFuture(businessException);
		}

		return CompletableFuture.failedFuture(new BusinessException(
				"PAYMENT_UNAVAILABLE",
				"Payment service is unavailable"
		));
	}

	private BusinessException findBusinessException(Throwable cause) {
		Throwable current = cause;
		while (current != null) {
			if (current instanceof BusinessException businessException) {
				return businessException;
			}
			if (current instanceof CompletionException && current.getCause() != null) {
				current = current.getCause();
			}
			else {
				current = current.getCause();
			}
		}
		return null;
	}
}
