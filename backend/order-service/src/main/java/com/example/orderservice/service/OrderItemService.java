package com.example.orderservice.service;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderItemService {

    private final OrderItemRepository repository;
    private final OrderRepository orderRepository;

    public OrderItemService(OrderItemRepository repository, OrderRepository orderRepository) {
        this.repository = repository;
        this.orderRepository = orderRepository;
    }

    public List<OrderItem> getAll() {
        return repository.findAll();
    }

    public OrderItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy chi tiết món với ID: " + id));
    }

    public OrderItem create(OrderItem item) {
        if (item.getOrder() == null || item.getOrder().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phải cung cấp order.id cho chi tiết đơn hàng");
        }
        Order order = orderRepository.findById(item.getOrder().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tồn tại phiếu gọi món với ID: " + item.getOrder().getId()));
        item.setOrder(order);

        if (item.getQuantity() == null || item.getQuantity() < 1) {
            item.setQuantity(1);
        }
        BigDecimal subTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        item.setSubTotal(subTotal);

        OrderItem saved = repository.save(item);
        recalculateOrderTotal(order.getId());
        return saved;
    }

    public OrderItem update(Long id, OrderItem updatedItem) {
        OrderItem existing = getById(id);
        if (updatedItem.getMenuItemId() != null) {
            existing.setMenuItemId(updatedItem.getMenuItemId());
        }
        if (updatedItem.getMenuItemName() != null) {
            existing.setMenuItemName(updatedItem.getMenuItemName());
        }
        if (updatedItem.getQuantity() != null && updatedItem.getQuantity() >= 1) {
            existing.setQuantity(updatedItem.getQuantity());
        }
        if (updatedItem.getUnitPrice() != null) {
            existing.setUnitPrice(updatedItem.getUnitPrice());
        }
        if (updatedItem.getNote() != null) {
            existing.setNote(updatedItem.getNote());
        }
        BigDecimal subTotal = existing.getUnitPrice().multiply(BigDecimal.valueOf(existing.getQuantity()));
        existing.setSubTotal(subTotal);

        OrderItem saved = repository.save(existing);
        recalculateOrderTotal(existing.getOrder().getId());
        return saved;
    }

    public void delete(Long id) {
        OrderItem existing = getById(id);
        Long orderId = existing.getOrder().getId();
        repository.delete(existing);
        recalculateOrderTotal(orderId);
    }

    private void recalculateOrderTotal(Long orderId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            List<OrderItem> items = repository.findByOrderId(orderId);
            BigDecimal total = items.stream()
                    .map(OrderItem::getSubTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            order.setTotalAmount(total);
            orderRepository.save(order);
        });
    }
}
