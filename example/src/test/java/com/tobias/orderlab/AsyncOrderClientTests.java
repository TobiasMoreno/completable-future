package com.tobias.orderlab;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.tobias.orderlab.clients.AsyncOrderClient;

@SpringBootTest(properties = "order.processing.executor.thread-name-prefix=async-test-order-")
class AsyncOrderClientTests {

	@Autowired
	private AsyncOrderClient asyncOrderClient;

	@Test
	void asyncMethodsRunOnConfiguredOrderExecutor() throws Exception {
		String threadName = asyncOrderClient.currentThreadNameAsync().get(1, TimeUnit.SECONDS);

		assertThat(threadName).startsWith("async-test-order-");
	}
}
