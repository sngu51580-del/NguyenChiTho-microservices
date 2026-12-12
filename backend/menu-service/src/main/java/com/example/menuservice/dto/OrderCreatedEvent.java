package com.example.menuservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Sự kiện đơn hàng mới nhận bất đồng bộ từ Order Service qua RabbitMQ (Lab 04 - Câu D).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderCreatedEvent(
        Long orderId,
        String customerName,
        BigDecimal totalAmount,
        LocalDateTime orderTime,
        List<OrderItemEvent> items
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrderItemEvent(
            Long menuItemId,
            String menuItemName,
            Integer quantity
    ) {
    }
}
