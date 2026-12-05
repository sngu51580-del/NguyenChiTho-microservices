package com.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Dữ liệu nhận về từ Menu Service (GET /api/menu-items/{id}).
 * Chỉ khai báo những thuộc tính Order Service cần dùng.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        Boolean available
) {
}
