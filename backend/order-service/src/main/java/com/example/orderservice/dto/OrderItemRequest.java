package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(

        @NotNull(message = "Mã món không được để trống")
        @Positive(message = "Mã món không hợp lệ")
        Long menuItemId,

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải lớn hơn 0")
        Integer quantity,

        @Size(max = 255, message = "Ghi chú món tối đa 255 ký tự")
        String note
) {
}
