package com.tobias.orderlab.clients;

import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.tobias.orderlab.clients.PricingClient.Price;
import com.tobias.orderlab.clients.StockClient.Stock;
import com.tobias.orderlab.clients.UserClient.User;

@Component
public class AsyncOrderClient {

	private final UserClient userClient;
	private final StockClient stockClient;
	private final PricingClient pricingClient;

	public AsyncOrderClient(UserClient userClient, StockClient stockClient, PricingClient pricingClient) {
		this.userClient = userClient;
		this.stockClient = stockClient;
		this.pricingClient = pricingClient;
	}

	@Async("orderProcessingExecutor")
	public CompletableFuture<User> getUserAsync(Long userId) {
		return CompletableFuture.completedFuture(userClient.getUser(userId));
	}

	@Async("orderProcessingExecutor")
	public CompletableFuture<Stock> checkStockAsync(Long productId, int quantity) {
		return CompletableFuture.completedFuture(stockClient.checkStock(productId, quantity));
	}

	@Async("orderProcessingExecutor")
	public CompletableFuture<Price> calculatePriceAsync(Long productId, int quantity) {
		return CompletableFuture.completedFuture(pricingClient.calculatePrice(productId, quantity));
	}

	@Async("orderProcessingExecutor")
	public CompletableFuture<String> currentThreadNameAsync() {
		return CompletableFuture.completedFuture(Thread.currentThread().getName());
	}
}
