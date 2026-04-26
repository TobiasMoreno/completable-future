package com.tobias.orderlab.clients;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.tobias.orderlab.shared.SleepUtils;

@Component
public class PricingClient {

	private static final long LATENCY_MILLIS = 120;

	public Price calculatePrice(Long productId, int quantity) {
		SleepUtils.sleep(LATENCY_MILLIS);

		BigDecimal unitPrice = BigDecimal.valueOf(15 + productId).setScale(2, RoundingMode.HALF_UP);
		BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
		return new Price(productId, unitPrice, totalAmount);
	}

	public record Price(Long productId, BigDecimal unitPrice, BigDecimal totalAmount) {
	}
}
