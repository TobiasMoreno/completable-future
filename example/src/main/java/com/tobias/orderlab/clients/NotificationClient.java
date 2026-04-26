package com.tobias.orderlab.clients;

import org.springframework.stereotype.Component;

import com.tobias.orderlab.shared.SleepUtils;

@Component
public class NotificationClient {

	private static final long LATENCY_MILLIS = 80;

	public void sendOrderCreated(Long orderId, Long userId) {
		SleepUtils.sleep(LATENCY_MILLIS);
	}
}
