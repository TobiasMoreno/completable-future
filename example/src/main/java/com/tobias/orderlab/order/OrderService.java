package com.tobias.orderlab.order;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.tobias.orderlab.clients.AsyncOrderClient;
import com.tobias.orderlab.clients.NotificationClient;
import com.tobias.orderlab.clients.PricingClient.Price;
import com.tobias.orderlab.clients.StockClient.Stock;
import com.tobias.orderlab.clients.UserClient.User;
import com.tobias.orderlab.order.dto.CreateOrderRequest;
import com.tobias.orderlab.order.dto.OrderResponse;
import com.tobias.orderlab.shared.BusinessException;

@Service
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	private final AsyncOrderClient asyncOrderClient;
	private final PaymentService paymentService;
	private final NotificationClient notificationClient;
	private final OrderRepository orderRepository;
	private final OrderMetrics orderMetrics;

	public OrderService(
			AsyncOrderClient asyncOrderClient,
			PaymentService paymentService,
			NotificationClient notificationClient,
			OrderRepository orderRepository,
			OrderMetrics orderMetrics
	) {
		this.asyncOrderClient = asyncOrderClient;
		this.paymentService = paymentService;
		this.notificationClient = notificationClient;
		this.orderRepository = orderRepository;
		this.orderMetrics = orderMetrics;
	}

	public OrderResponse createOrder(CreateOrderRequest request) {
		long startNanos = System.nanoTime();
		log.info(
				"event=order.create.start userId={} productId={} quantity={}",
				request.userId(),
				request.productId(),
				request.quantity()
		);

		try {
			CompletableFuture<User> userFuture = asyncOrderClient.getUserAsync(request.userId());
			CompletableFuture<Stock> stockFuture = asyncOrderClient.checkStockAsync(
					request.productId(),
					request.quantity()
			);
			CompletableFuture<Price> priceFuture = asyncOrderClient.calculatePriceAsync(
					request.productId(),
					request.quantity()
			);

			awaitPrerequisites(userFuture, stockFuture, priceFuture);

			User user = userFuture.join();
			Price price = priceFuture.join();
			awaitFuture(paymentService.processPaymentAsync(user.id(), request.productId(), price.totalAmount()));

			Order order = Order.completed(user.id(), request.productId(), request.quantity(), price.totalAmount());
			Order savedOrder = orderRepository.save(order);
			notificationClient.sendOrderCreated(savedOrder.getId(), user.id());

			long durationNanos = System.nanoTime() - startNanos;
			long processingTimeMillis = TimeUnit.NANOSECONDS.toMillis(durationNanos);
			orderMetrics.recordSuccess(durationNanos);
			log.info(
					"event=order.create.success orderId={} userId={} productId={} quantity={} durationMs={}",
					savedOrder.getId(),
					savedOrder.getUserId(),
					savedOrder.getProductId(),
					savedOrder.getQuantity(),
					processingTimeMillis
			);
			return OrderResponse.from(savedOrder, processingTimeMillis);
		}
		catch (BusinessException exception) {
			long durationNanos = System.nanoTime() - startNanos;
			orderMetrics.recordFailure(durationNanos, exception.getCode());
			log.warn(
					"event=order.create.failure userId={} productId={} quantity={} code={} durationMs={}",
					request.userId(),
					request.productId(),
					request.quantity(),
					exception.getCode(),
					TimeUnit.NANOSECONDS.toMillis(durationNanos)
			);
			throw exception;
		}
	}

	private void awaitPrerequisites(CompletableFuture<?>... futures) {
		try {
			CompletableFuture.allOf(futures).join();
		}
		catch (CompletionException exception) {
			throw unwrapCompletionException(exception);
		}
	}

	private <T> T awaitFuture(CompletableFuture<T> future) {
		try {
			return future.join();
		}
		catch (CompletionException exception) {
			throw unwrapCompletionException(exception);
		}
	}

	private RuntimeException unwrapCompletionException(CompletionException exception) {
		Throwable cause = exception.getCause();
		if (cause instanceof BusinessException businessException) {
			return businessException;
		}
		if (cause instanceof RuntimeException runtimeException) {
			return runtimeException;
		}
		return exception;
	}
}
