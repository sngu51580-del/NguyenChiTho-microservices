package com.example.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PaymentRequest(

        @NotNull(message = "Mã phiếu gọi món không được để trống")
        @Positive(message = "Mã phiếu gọi món không hợp lệ")
        Long orderId,

        @Positive(message = "Mã khách hàng không hợp lệ")
        Long customerId,

        @NotBlank(message = "Phương thức thanh toán không được để trống")
        @Pattern(regexp = "CASH|BANK_TRANSFER|E_WALLET",
                message = "Phương thức thanh toán phải là CASH, BANK_TRANSFER hoặc E_WALLET")
        String paymentMethod,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {
}
