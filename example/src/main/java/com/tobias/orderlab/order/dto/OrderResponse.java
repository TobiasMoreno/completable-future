package com.tobias.orderlab.order.dto;

import java.math.BigDecimal;

import com.tobias.orderlab.order.Order;
import com.tobias.orderlab.order.OrderStatus;

public record OrderResponse(
		Long orderId,
		Long userId,
		Long productId,
		Integer quantity,
		BigDecimal totalAmount,
		OrderStatus status,
		long processingTimeMillis
) {

	public static OrderResponse from(Order order, long processingTimeMillis) {
		return new OrderResponse(
				order.getId(),
				order.getUserId(),
				order.getProductId(),
				order.getQuantity(),
				order.getTotalAmount(),
				order.getStatus(),
				processingTimeMillis
		);
	}
}
