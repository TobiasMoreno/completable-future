package com.tobias.orderlab.order;

import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

@Component
public class OrderMetrics {

	public static final String CREATION_DURATION = "order.creation.duration";
	public static final String CREATION_SUCCESS = "order.creation.success";
	public static final String CREATION_FAILURE = "order.creation.failure";

	private final MeterRegistry meterRegistry;
	private final Timer creationDuration;
	private final Counter creationSuccess;

	public OrderMetrics(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
		this.creationDuration = Timer.builder(CREATION_DURATION)
				.description("End-to-end order creation duration")
				.register(meterRegistry);
		this.creationSuccess = Counter.builder(CREATION_SUCCESS)
				.description("Successful order creations")
				.register(meterRegistry);
	}

	public void recordSuccess(long durationNanos) {
		creationDuration.record(durationNanos, TimeUnit.NANOSECONDS);
		creationSuccess.increment();
	}

	public void recordFailure(long durationNanos, String code) {
		creationDuration.record(durationNanos, TimeUnit.NANOSECONDS);
		Counter.builder(CREATION_FAILURE)
				.description("Failed order creations")
				.tag("code", code)
				.register(meterRegistry)
				.increment();
	}
}
