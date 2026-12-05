package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TableRequest(

        @NotBlank(message = "Tên/số bàn không được để trống")
        @Size(max = 50, message = "Tên bàn tối đa 50 ký tự")
        String tableNumber,

        @NotNull(message = "Sức chứa không được để trống")
        @Min(value = 1, message = "Sức chứa phải ít nhất là 1")
        Integer capacity,

        @Pattern(regexp = "AVAILABLE|OCCUPIED|RESERVED",
                message = "Trạng thái bàn phải là AVAILABLE, OCCUPIED hoặc RESERVED")
        String status
) {
}
