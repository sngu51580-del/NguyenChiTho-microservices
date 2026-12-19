package com.example.paymentservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderSummaryResponse(
        Long id,
        String tableNumber,
        String customerName,
        BigDecimal totalAmount,
        String status
) {
}
