package com.example.orderservice.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Admin cập nhật thông tin chung của phiếu gọi món (không đổi danh sách món). */
public record OrderUpdateRequest(

        @Positive(message = "Mã bàn không hợp lệ")
        Long tableId,

        @Size(max = 100, message = "Tên khách hàng tối đa 100 ký tự")
        String customerName,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {
}
