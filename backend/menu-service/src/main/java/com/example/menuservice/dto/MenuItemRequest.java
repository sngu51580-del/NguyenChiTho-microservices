package com.example.menuservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MenuItemRequest(

        @NotBlank(message = "Tên món không được để trống")
        @Size(max = 150, message = "Tên món tối đa 150 ký tự")
        String name,

        @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
        String description,

        @NotNull(message = "Giá không được để trống")
        @Positive(message = "Giá phải lớn hơn 0")
        BigDecimal price,

        @Size(max = 500, message = "Đường dẫn ảnh tối đa 500 ký tự")
        String imageUrl,

        Boolean available,

        @Min(value = 0, message = "Số lượng tồn không được âm")
        Integer stockQuantity,

        @NotNull(message = "Phải chọn danh mục")
        @Positive(message = "Mã danh mục không hợp lệ")
        Long categoryId
) {
}
