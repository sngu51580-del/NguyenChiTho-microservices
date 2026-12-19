package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.dto.PaymentCompletedEvent;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.entity.ProcessedEvent;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerRepository;
import com.example.customerservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final ProcessedEventRepository processedEventRepository;

    public CustomerService(CustomerRepository customerRepository, ProcessedEventRepository processedEventRepository) {
        this.customerRepository = customerRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll(String keyword) {
        List<Customer> list = (keyword != null && !keyword.isBlank())
                ? customerRepository.findByFullNameContainingIgnoreCaseOrPhoneContaining(keyword.trim(), keyword.trim())
                : customerRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng có id: " + id));
        return toResponse(c);
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        Customer c = new Customer();
        c.setFullName(req.fullName().trim());
        c.setPhone(req.phone().trim());
        c.setEmail(req.email() != null && !req.email().isBlank() ? req.email().trim() : null);
        c.setPoints(0);
        c.setTier("BRONZE");
        Customer saved = customerRepository.save(c);
        log.info("Đã tạo khách hàng thành viên id={}, tên={}", saved.getId(), saved.getFullName());
        return toResponse(saved);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng có id: " + id));
        existing.setFullName(req.fullName().trim());
        existing.setPhone(req.phone().trim());
        existing.setEmail(req.email() != null && !req.email().isBlank() ? req.email().trim() : null);
        return toResponse(customerRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng có id: " + id);
        }
        customerRepository.deleteById(id);
    }

    /**
     * Xử lý sự kiện thanh toán thành công từ Payment Service (RabbitMQ):
     * - Chống xử lý trùng lặp bằng bảng processed_events (Idempotency)
     * - Cộng 1 điểm cho mỗi 10.000đ thanh toán và tự động nâng hạng thành viên
     */
    @Transactional
    public void processPaymentCompleted(PaymentCompletedEvent event) {
        if (event == null || event.eventId() == null || event.amount() == null
                || event.amount().compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[LỖI DỮ LIỆU] PaymentCompletedEvent không hợp lệ, bỏ qua: {}", event);
            return;
        }

        if (processedEventRepository.existsById(event.eventId())) {
            log.info("[IDEMPOTENCY] Bỏ qua sự kiện đã xử lý trước đó: eventId={}", event.eventId());
            return;
        }

        if (event.customerId() == null) {
            log.info("Đơn #{} là khách lẻ (không có customerId), bỏ qua tích điểm.", event.orderId());
            processedEventRepository.save(new ProcessedEvent(event.eventId()));
            return;
        }

        Customer customer = customerRepository.findById(event.customerId()).orElse(null);
        if (customer == null) {
            log.warn("Không tìm thấy khách hàng id={} để tích điểm cho đơn #{}", event.customerId(), event.orderId());
            return;
        }

        int earned = event.amount()
                .divide(BigDecimal.valueOf(10000), 0, RoundingMode.FLOOR)
                .intValue();
        int newPoints = (customer.getPoints() == null ? 0 : customer.getPoints()) + Math.max(earned, 1);
        customer.setPoints(newPoints);
        customer.setTier(calculateTier(newPoints));
        customerRepository.save(customer);

        processedEventRepository.save(new ProcessedEvent(event.eventId()));
        log.info("Đã tích +{} điểm cho khách '{}' (id={}) từ đơn #{}. Tổng điểm={}, Hạng={}",
                Math.max(earned, 1), customer.getFullName(), customer.getId(),
                event.orderId(), customer.getPoints(), customer.getTier());
    }

    private String calculateTier(int points) {
        if (points >= 100) return "VIP";
        if (points >= 50) return "GOLD";
        if (points >= 20) return "SILVER";
        return "BRONZE";
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getFullName(),
                c.getPhone(),
                c.getEmail(),
                c.getPoints(),
                c.getTier(),
                c.getCreatedAt()
        );
    }
}
