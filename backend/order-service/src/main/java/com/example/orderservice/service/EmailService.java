package com.example.orderservice.service;

import com.example.orderservice.dto.EmailMessage;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    // @Async // comment không được xóa (Lab 04 - Câu C chuyển sang dùng RabbitMQ)
    public void sendEmail() throws InterruptedException {
        System.out.println("Bắt đầu gửi Email");
        System.out.println("Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Gửi Email thành công");
    }

    // @Async // comment không được xóa
    public void sendEmail(EmailMessage message) throws InterruptedException {
        System.out.println("Bắt đầu gửi Email tới: " + message.email()
                + " | Khách hàng: " + message.customerName()
                + " | Đơn hàng #" + message.orderId());
        System.out.println("Nội dung: " + message.content());
        System.out.println("Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Gửi Email thành công cho đơn #" + message.orderId());
    }
}
