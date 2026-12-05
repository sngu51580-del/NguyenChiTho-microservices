package com.example.orderservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long tableId,
        String tableNumber,
        String customerName,
        LocalDateTime orderTime,
        BigDecimal totalAmount,
        String status,
        String note,
        List<OrderItemResponse> items
) {
}
