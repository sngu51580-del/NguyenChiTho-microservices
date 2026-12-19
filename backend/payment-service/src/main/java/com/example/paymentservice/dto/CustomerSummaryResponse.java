package com.example.paymentservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerSummaryResponse(
        Long id,
        String fullName,
        String phone,
        String tier
) {
}
