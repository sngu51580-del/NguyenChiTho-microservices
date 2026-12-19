package com.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        Boolean available,
        Integer stockQuantity
) {
}
