package com.tobias.orderlab.clients;

import org.springframework.stereotype.Component;

import com.tobias.orderlab.shared.BusinessException;
import com.tobias.orderlab.shared.SleepUtils;

@Component
public class UserClient {

	private static final long LATENCY_MILLIS = 150;

	public User getUser(Long userId) {
		SleepUtils.sleep(LATENCY_MILLIS);

		if (userId == 404) {
			throw new BusinessException("USER_NOT_FOUND", "User not found");
		}

		return new User(userId, "user-" + userId);
	}

	public record User(Long id, String name) {
	}
}
