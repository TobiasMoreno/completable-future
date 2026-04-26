package com.tobias.orderlab.clients;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.tobias.orderlab.shared.BusinessException;
import com.tobias.orderlab.shared.SleepUtils;

@Component
public class PaymentClient {

	private static final long LATENCY_MILLIS = 250;
	private static final long SLOW_PAYMENT_LATENCY_MILLIS = 1_000;

	public Payment processPayment(Long userId, Long productId, BigDecimal amount) {
		SleepUtils.sleep(LATENCY_MILLIS);

		if (productId == 77) {
			SleepUtils.sleep(SLOW_PAYMENT_LATENCY_MILLIS);
		}

		if (productId == 13) {
			throw new BusinessException("PAYMENT_FAILED", "Payment could not be processed");
		}

		return new Payment("pay-" + userId + "-" + productId, amount, true);
	}

	public record Payment(String paymentId, BigDecimal amount, boolean approved) {
	}
}
