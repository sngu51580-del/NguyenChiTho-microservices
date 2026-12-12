package com.example.orderservice.controller;

import com.example.orderservice.dto.EmailMessage;
import com.example.orderservice.messaging.EmailProducer;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

    private final EmailProducer emailProducer;

    public AsyncDemoController(EmailProducer emailProducer) {
        this.emailProducer = emailProducer;
    }

    @PostMapping("/order")
    public String createOrder(@RequestBody(required = false) EmailMessage request) throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000); // Mô phỏng xử lý đơn hàng
        System.out.println("Lưu đơn hàng thành công");

        // emailService.sendEmail(); // comment không được xóa

        EmailMessage message = (request != null)
                ? request
                : new EmailMessage(1L, "Nguyễn Chí Thọ", "khachhang@cafe.vn", "Gửi Email xác nhận đơn hàng");

        emailProducer.sendMessage(message);
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }
}
