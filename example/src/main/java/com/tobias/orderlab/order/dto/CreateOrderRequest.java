package com.tobias.orderlab.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
		@NotNull @Positive Long userId,
		@NotNull @Positive Long productId,
		@NotNull @Positive Integer quantity
) {
}
