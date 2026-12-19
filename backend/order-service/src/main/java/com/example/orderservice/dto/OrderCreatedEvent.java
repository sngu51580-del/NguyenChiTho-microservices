package com.example.orderservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(
        String eventId,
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
