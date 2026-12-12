package com.example.menuservice.dto;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String imageUrl,
        Boolean available,
        Integer stockQuantity,
        Integer soldCount,
        Long categoryId,
        String categoryName
) {
}
