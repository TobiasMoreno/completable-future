package com.tobias.orderlab.clients;

import org.springframework.stereotype.Component;

import com.tobias.orderlab.shared.BusinessException;
import com.tobias.orderlab.shared.SleepUtils;

@Component
public class StockClient {

	private static final long LATENCY_MILLIS = 200;
	private static final int DEFAULT_AVAILABLE_STOCK = 10;

	public Stock checkStock(Long productId, int quantity) {
		SleepUtils.sleep(LATENCY_MILLIS);

		int available = productId == 99 ? 0 : DEFAULT_AVAILABLE_STOCK;
		if (quantity > available) {
			throw new BusinessException(
					"OUT_OF_STOCK",
					"Requested quantity is greater than available stock"
			);
		}

		return new Stock(productId, available);
	}

	public record Stock(Long productId, int available) {
	}
}
