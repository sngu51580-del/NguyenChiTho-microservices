package com.example.paymentservice.repository;

import com.example.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    boolean existsByOrderId(Long orderId);
    Optional<Payment> findByOrderId(Long orderId);
    List<Payment> findAllByOrderByPaidAtDesc();
    List<Payment> findByPaymentMethodOrderByPaidAtDesc(String paymentMethod);
}
