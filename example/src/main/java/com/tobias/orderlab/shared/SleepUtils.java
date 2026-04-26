package com.tobias.orderlab.shared;

public final class SleepUtils {

	private SleepUtils() {
	}

	public static void sleep(long millis) {
		try {
			Thread.sleep(millis);
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Thread interrupted while simulating latency", exception);
		}
	}
}
