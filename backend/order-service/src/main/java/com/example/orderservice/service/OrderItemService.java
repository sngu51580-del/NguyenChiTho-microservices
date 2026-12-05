package com.example.orderservice.service;

import com.example.orderservice.client.MenuClient;
import com.example.orderservice.dto.MenuItemResponse;
import com.example.orderservice.dto.OrderItemCreateRequest;
import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.dto.OrderItemUpdateRequest;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final MenuClient menuClient;

    public OrderItemService(
            OrderItemRepository orderItemRepository,
            OrderRepository orderRepository,
            MenuClient menuClient
    ) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.menuClient = menuClient;
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponse> getAll(Long orderId) {
        List<OrderItem> items = (orderId != null)
                ? orderItemRepository.findByOrderId(orderId)
                : orderItemRepository.findAll();
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderItemResponse getById(Long id) {
        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết món có id: " + id));
        return toResponse(item);
    }

    @Transactional
    public OrderItemResponse create(OrderItemCreateRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + request.orderId()));

        MenuItemResponse menuItem;
        try {
            menuItem = menuClient.getById(request.menuItemId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Không tìm thấy món có id: " + request.menuItemId());
        }

        if (menuItem == null) {
            throw new ResourceNotFoundException("Không tìm thấy món có id: " + request.menuItemId());
        }
        if (Boolean.FALSE.equals(menuItem.available())) {
            throw new BadRequestException("Món '" + menuItem.name() + "' hiện đang tạm hết");
        }

        BigDecimal unitPrice = menuItem.price();
        BigDecimal subTotal = unitPrice.multiply(BigDecimal.valueOf(request.quantity()));

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setMenuItemId(menuItem.id());
        item.setMenuItemName(menuItem.name());
        item.setQuantity(request.quantity());
        item.setUnitPrice(unitPrice);
        item.setSubTotal(subTotal);
        item.setNote(request.note() != null ? request.note().trim() : null);

        OrderItem saved = orderItemRepository.save(item);
        order.getOrderItems().add(saved);
        recalculateOrderTotal(order);

        return toResponse(saved);
    }

    @Transactional
    public OrderItemResponse update(Long id, OrderItemUpdateRequest request) {
        OrderItem existing = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết món có id: " + id));

        existing.setQuantity(request.quantity());
        existing.setNote(request.note() != null ? request.note().trim() : null);
        existing.setSubTotal(existing.getUnitPrice().multiply(BigDecimal.valueOf(request.quantity())));

        OrderItem saved = orderItemRepository.save(existing);
        recalculateOrderTotal(existing.getOrder());

        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        OrderItem existing = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết món có id: " + id));
        Order order = existing.getOrder();
        order.getOrderItems().remove(existing);
        orderItemRepository.delete(existing);
        recalculateOrderTotal(order);
    }

    private void recalculateOrderTotal(Order order) {
        BigDecimal total = orderItemRepository.findByOrderId(order.getId()).stream()
                .map(OrderItem::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        orderRepository.save(order);
    }

    private OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getOrder() != null ? item.getOrder().getId() : null,
                item.getMenuItemId(),
                item.getMenuItemName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubTotal(),
                item.getNote()
        );
    }
}
