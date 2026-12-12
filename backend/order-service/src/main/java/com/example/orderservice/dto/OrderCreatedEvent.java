package com.example.orderservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Sự kiện gửi bất đồng bộ qua RabbitMQ khi tạo phiếu gọi món thành công (Lab 04 - Câu D).
 */
public record OrderCreatedEvent(
        Long orderId,
        String customerName,
        BigDecimal totalAmount,
        LocalDateTime orderTime,
        List<OrderItemEvent> items
) {
    public record OrderItemEvent(
            Long menuItemId,
            String menuItemName,
            Integer quantity
    ) {
    }
}
