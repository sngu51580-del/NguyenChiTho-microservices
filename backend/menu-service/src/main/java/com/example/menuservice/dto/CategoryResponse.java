package com.example.menuservice.dto;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        Boolean active,
        long menuItemCount
) {
}
