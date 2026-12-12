package com.example.orderservice.dto;

/**
 * DTO (Record) chứa thông tin gửi Email xác nhận dạng JSON qua RabbitMQ (Lab 04 - Câu C).
 */
public record EmailMessage(
        Long orderId,
        String customerName,
        String email,
        String content
) {
}
