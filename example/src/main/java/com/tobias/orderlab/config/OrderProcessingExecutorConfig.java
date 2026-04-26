package com.tobias.orderlab.config;

import java.util.concurrent.Executor;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;

@Configuration
@EnableAsync
@EnableConfigurationProperties(OrderProcessingExecutorProperties.class)
public class OrderProcessingExecutorConfig {

	@Bean(name = "orderProcessingExecutor")
	public Executor orderProcessingExecutor(
			OrderProcessingExecutorProperties properties,
			MeterRegistry meterRegistry
	) {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(properties.getCorePoolSize());
		executor.setMaxPoolSize(properties.getMaxPoolSize());
		executor.setQueueCapacity(properties.getQueueCapacity());
		executor.setThreadNamePrefix(properties.getThreadNamePrefix());
		executor.initialize();
		bindExecutorMetrics(executor, meterRegistry);
		return executor;
	}

	private void bindExecutorMetrics(ThreadPoolTaskExecutor executor, MeterRegistry meterRegistry) {
		Gauge.builder("order.executor.active", executor, ThreadPoolTaskExecutor::getActiveCount)
				.description("Active order processing executor threads")
				.register(meterRegistry);
		Gauge.builder("order.executor.pool.size", executor, ThreadPoolTaskExecutor::getPoolSize)
				.description("Current order processing executor pool size")
				.register(meterRegistry);
		Gauge.builder("order.executor.queue.size", executor, this::queueSize)
				.description("Current order processing executor queue size")
				.register(meterRegistry);
		Gauge.builder("order.executor.queue.remaining", executor, this::queueRemainingCapacity)
				.description("Remaining order processing executor queue capacity")
				.register(meterRegistry);
	}

	private int queueSize(ThreadPoolTaskExecutor executor) {
		return executor.getThreadPoolExecutor().getQueue().size();
	}

	private int queueRemainingCapacity(ThreadPoolTaskExecutor executor) {
		return executor.getThreadPoolExecutor().getQueue().remainingCapacity();
	}
}
