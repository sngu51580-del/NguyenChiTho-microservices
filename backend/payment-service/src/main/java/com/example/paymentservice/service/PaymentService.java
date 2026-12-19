package com.example.paymentservice.service;

import com.example.paymentservice.client.CustomerClient;
import com.example.paymentservice.client.OrderClient;
import com.example.paymentservice.dto.*;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.exception.BadRequestException;
import com.example.paymentservice.exception.ResourceNotFoundException;
import com.example.paymentservice.messaging.PaymentEventProducer;
import com.example.paymentservice.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final CustomerClient customerClient;
    private final PaymentEventProducer paymentEventProducer;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            CustomerClient customerClient,
            PaymentEventProducer paymentEventProducer
    ) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.customerClient = customerClient;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAll(String method) {
        List<Payment> list = (method != null && !method.isBlank())
                ? paymentRepository.findByPaymentMethodOrderByPaidAtDesc(method.trim().toUpperCase())
                : paymentRepository.findAllByOrderByPaidAtDesc();
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(Long id) {
        Payment p = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn thanh toán id: " + id));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByOrderId(Long orderId) {
        Payment p = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Chưa có hóa đơn thanh toán cho đơn #" + orderId));
        return toResponse(p);
    }

    /**
     * Quy trình nghiệp vụ 2 (Lab 05 - Kết hợp RestClient + RabbitMQ):
     * 1. RestClient gọi order-service kiểm tra đơn tồn tại, trạng thái hợp lệ và lấy đúng tổng tiền
     * 2. RestClient gọi customer-service (nếu có customerId) xác thực khách hàng thành viên
     * 3. Lưu hóa đơn thanh toán vào MySQL (payment_db)
     * 4. Gửi RabbitMQ PaymentCompletedEvent tới order-service (hoàn thành đơn & mở bàn) và customer-service (tích điểm)
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest req) {
        if (paymentRepository.existsByOrderId(req.orderId())) {
            throw new BadRequestException("Đơn hàng #" + req.orderId() + " đã được thanh toán trước đó");
        }

        OrderSummaryResponse order;
        try {
            order = orderClient.getById(req.orderId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + req.orderId());
        }

        if (order == null) {
            throw new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + req.orderId());
        }
        if ("CANCELLED".equals(order.status())) {
            throw new BadRequestException("Không thể thanh toán cho đơn hàng đã bị hủy");
        }
        if ("COMPLETED".equals(order.status())) {
            throw new BadRequestException("Đơn hàng #" + req.orderId() + " đã hoàn thành");
        }

        String customerName = order.customerName();
        if (req.customerId() != null) {
            try {
                CustomerSummaryResponse customer = customerClient.getById(req.customerId());
                if (customer != null && customer.fullName() != null) {
                    customerName = customer.fullName();
                }
            } catch (HttpClientErrorException.NotFound ex) {
                throw new ResourceNotFoundException("Không tìm thấy khách hàng thành viên có id: " + req.customerId());
            }
        }

        Payment payment = new Payment();
        payment.setOrderId(order.id());
        payment.setCustomerId(req.customerId());
        payment.setCustomerName(customerName);
        payment.setAmount(order.totalAmount());
        payment.setPaymentMethod(req.paymentMethod());
        payment.setStatus("PAID");
        payment.setPaidAt(LocalDateTime.now());
        payment.setNote(req.note() != null ? req.note().trim() : null);

        Payment saved = paymentRepository.save(payment);
        log.info("Đã lập hóa đơn thanh toán #{} cho đơn #{}, số tiền={}, phương thức={}",
                saved.getId(), saved.getOrderId(), saved.getAmount(), saved.getPaymentMethod());

        PaymentCompletedEvent event = new PaymentCompletedEvent(
                "PAY-" + saved.getId() + "-" + UUID.randomUUID().toString().substring(0, 8),
                saved.getId(),
                saved.getOrderId(),
                saved.getCustomerId(),
                saved.getCustomerName(),
                saved.getAmount(),
                saved.getPaymentMethod(),
                saved.getPaidAt()
        );
        paymentEventProducer.sendPaymentCompleted(event);

        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse refund(Long id) {
        Payment existing = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn thanh toán id: " + id));
        if ("REFUNDED".equals(existing.getStatus())) {
            throw new BadRequestException("Hóa đơn #" + id + " đã được hoàn tiền trước đó");
        }
        existing.setStatus("REFUNDED");
        return toResponse(paymentRepository.save(existing));
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getOrderId(),
                p.getCustomerId(),
                p.getCustomerName(),
                p.getAmount(),
                p.getPaymentMethod(),
                p.getStatus(),
                p.getPaidAt(),
                p.getNote()
        );
    }
}
