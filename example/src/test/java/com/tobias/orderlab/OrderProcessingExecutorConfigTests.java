package com.tobias.orderlab;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@SpringBootTest(properties = {
		"order.processing.executor.core-pool-size=2",
		"order.processing.executor.max-pool-size=3",
		"order.processing.executor.queue-capacity=7",
		"order.processing.executor.thread-name-prefix=test-order-worker-"
})
class OrderProcessingExecutorConfigTests {

	@Autowired
	@Qualifier("orderProcessingExecutor")
	private TaskExecutor orderProcessingExecutor;

	@Test
	void configuresOrderProcessingExecutorFromProperties() {
		assertThat(orderProcessingExecutor).isInstanceOf(ThreadPoolTaskExecutor.class);

		ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) orderProcessingExecutor;
		assertThat(executor.getCorePoolSize()).isEqualTo(2);
		assertThat(executor.getMaxPoolSize()).isEqualTo(3);
		assertThat(executor.getQueueCapacity()).isEqualTo(7);
		assertThat(executor.getThreadNamePrefix()).isEqualTo("test-order-worker-");
	}
}
