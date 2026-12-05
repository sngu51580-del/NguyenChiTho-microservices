package com.example.orderservice.dto;

public record TableResponse(
        Long id,
        String tableNumber,
        Integer capacity,
        String status
) {
}
