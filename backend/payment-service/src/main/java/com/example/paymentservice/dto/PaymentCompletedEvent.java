package com.example.paymentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentCompletedEvent(
        String eventId,
        Long paymentId,
        Long orderId,
        Long customerId,
        String customerName,
        BigDecimal amount,
        String paymentMethod,
        LocalDateTime paidAt
) {
}
