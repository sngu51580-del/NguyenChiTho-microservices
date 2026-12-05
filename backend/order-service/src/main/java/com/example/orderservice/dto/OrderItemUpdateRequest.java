package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Sửa số lượng / ghi chú của 1 món trong phiếu. */
public record OrderItemUpdateRequest(

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải lớn hơn 0")
        Integer quantity,

        @Size(max = 255, message = "Ghi chú món tối đa 255 ký tự")
        String note
) {
}
