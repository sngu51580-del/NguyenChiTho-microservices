package com.example.orderservice.service;

import com.example.orderservice.entity.CafeTable;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.repository.CafeTableRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final CafeTableRepository tableRepository;

    public OrderService(OrderRepository repository, CafeTableRepository tableRepository) {
        this.repository = repository;
        this.tableRepository = tableRepository;
    }

    public List<Order> getAll() {
        return repository.findAll();
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu gọi món với ID: " + id));
    }

    public Order create(Order order) {
        if (order.getOrderTime() == null) {
            order.setOrderTime(LocalDateTime.now());
        }
        if (order.getStatus() == null || order.getStatus().isBlank()) {
            order.setStatus("PENDING");
        }
        if (order.getTable() != null && order.getTable().getId() != null) {
            CafeTable table = tableRepository.findById(order.getTable().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tồn tại bàn với ID: " + order.getTable().getId()));
            order.setTable(table);
        }

        BigDecimal total = BigDecimal.ZERO;
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItem item : order.getOrderItems()) {
                item.setOrder(order);
                if (item.getQuantity() == null || item.getQuantity() < 1) {
                    item.setQuantity(1);
                }
                if (item.getUnitPrice() != null) {
                    BigDecimal subTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    item.setSubTotal(subTotal);
                    total = total.add(subTotal);
                }
            }
            order.setTotalAmount(total);
        } else if (order.getTotalAmount() == null) {
            order.setTotalAmount(BigDecimal.ZERO);
        }

        return repository.save(order);
    }

    public Order update(Long id, Order updatedOrder) {
        Order existing = getById(id);
        if (updatedOrder.getCustomerName() != null) {
            existing.setCustomerName(updatedOrder.getCustomerName());
        }
        if (updatedOrder.getStatus() != null && !updatedOrder.getStatus().isBlank()) {
            existing.setStatus(updatedOrder.getStatus());
        }
        if (updatedOrder.getNote() != null) {
            existing.setNote(updatedOrder.getNote());
        }
        if (updatedOrder.getTotalAmount() != null) {
            existing.setTotalAmount(updatedOrder.getTotalAmount());
        }
        if (updatedOrder.getTable() != null && updatedOrder.getTable().getId() != null) {
            CafeTable table = tableRepository.findById(updatedOrder.getTable().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tồn tại bàn với ID: " + updatedOrder.getTable().getId()));
            existing.setTable(table);
        }
        return repository.save(existing);
    }

    public void delete(Long id) {
        Order existing = getById(id);
        repository.delete(existing);
    }
}
