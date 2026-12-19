package com.example.customerservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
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
