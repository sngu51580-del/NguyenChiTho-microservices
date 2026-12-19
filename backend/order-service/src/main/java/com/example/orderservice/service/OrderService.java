package com.example.orderservice.service;

import com.example.orderservice.client.MenuClient;
import com.example.orderservice.dto.*;
import com.example.orderservice.entity.CafeTable;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.ProcessedEvent;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.messaging.OrderEventProducer;
import com.example.orderservice.repository.CafeTableRepository;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CafeTableRepository cafeTableRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final MenuClient menuClient;
    private final OrderEventProducer orderEventProducer;

    public OrderService(
            OrderRepository orderRepository,
            CafeTableRepository cafeTableRepository,
            ProcessedEventRepository processedEventRepository,
            MenuClient menuClient,
            OrderEventProducer orderEventProducer
    ) {
        this.orderRepository = orderRepository;
        this.cafeTableRepository = cafeTableRepository;
        this.processedEventRepository = processedEventRepository;
        this.menuClient = menuClient;
        this.orderEventProducer = orderEventProducer;
    }

    /**
     * Endpoint thử nghiệm giao tiếp sang Menu Service (Câu B).
     */
    public MenuItemResponse getMenuItemFromMenuService(Long menuItemId) {
        return menuClient.getById(menuItemId);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orderRepository.findAllByOrderByOrderTimeDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + id));
        return toResponse(order);
    }

    /**
     * Tạo phiếu gọi món mới (Câu C):
     * - Gọi MenuClient lấy thông tin món và đơn giá mới nhất từ menu-service
     * - Tính thành tiền từng món và tổng tiền phiếu
     * - Lưu Order và danh sách OrderItem trong 1 giao dịch (@Transactional)
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName() != null ? request.customerName().trim() : null);
        order.setNote(request.note() != null ? request.note().trim() : null);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus("PENDING");

        CafeTable table = null;
        if (request.tableId() != null) {
            table = cafeTableRepository.findById(request.tableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn có id: " + request.tableId()));
            order.setTable(table);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.items()) {
            MenuItemResponse menuItem;
            try {
                menuItem = menuClient.getById(itemReq.menuItemId());
            } catch (HttpClientErrorException.NotFound ex) {
                throw new ResourceNotFoundException("Không tìm thấy món có id: " + itemReq.menuItemId());
            }

            if (menuItem == null) {
                throw new ResourceNotFoundException("Không tìm thấy món có id: " + itemReq.menuItemId());
            }
            if (Boolean.FALSE.equals(menuItem.available())) {
                throw new BadRequestException("Món '" + menuItem.name() + "' hiện đang tạm hết");
            }
            if (menuItem.stockQuantity() != null && itemReq.quantity() > menuItem.stockQuantity()) {
                throw new BadRequestException("Món '" + menuItem.name() + "' chỉ còn "
                        + menuItem.stockQuantity() + " suất, không đủ số lượng yêu cầu");
            }

            BigDecimal unitPrice = menuItem.price();
            BigDecimal subTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity()));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setMenuItemId(menuItem.id());
            item.setMenuItemName(menuItem.name());
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(unitPrice);
            item.setSubTotal(subTotal);
            item.setNote(itemReq.note() != null ? itemReq.note().trim() : null);

            order.getOrderItems().add(item);
            totalAmount = totalAmount.add(subTotal);
        }

        order.setTotalAmount(totalAmount);

        if (table != null) {
            table.setStatus("OCCUPIED");
            cafeTableRepository.save(table);
        }

        Order saved = orderRepository.save(order);

        // Lab 04 (Câu D): Gửi sự kiện bất đồng bộ sang Menu Service qua RabbitMQ để cập nhật tồn kho & lượt bán
        List<OrderCreatedEvent.OrderItemEvent> itemEvents = saved.getOrderItems().stream()
                .map(it -> new OrderCreatedEvent.OrderItemEvent(
                        it.getMenuItemId(),
                        it.getMenuItemName(),
                        it.getQuantity()
                ))
                .toList();
        OrderCreatedEvent event = new OrderCreatedEvent(
                "ORD-" + saved.getId() + "-" + UUID.randomUUID().toString().substring(0, 8),
                saved.getId(),
                saved.getCustomerName(),
                saved.getTotalAmount(),
                saved.getOrderTime(),
                itemEvents
        );
        orderEventProducer.sendOrderCreated(event);
        log.info("Đã tạo phiếu gọi món #{} (tổng={}) và gửi OrderCreatedEvent eventId={}",
                saved.getId(), saved.getTotalAmount(), event.eventId());

        return toResponse(saved);
    }

    @Transactional
    public OrderResponse update(Long id, OrderUpdateRequest request) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + id));

        if ("COMPLETED".equals(existing.getStatus())) {
            throw new BadRequestException("Không thể chỉnh sửa phiếu gọi món đã hoàn thành");
        }

        if (request.tableId() != null) {
            CafeTable newTable = cafeTableRepository.findById(request.tableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn có id: " + request.tableId()));
            existing.setTable(newTable);
        } else {
            existing.setTable(null);
        }

        existing.setCustomerName(request.customerName() != null ? request.customerName().trim() : null);
        existing.setNote(request.note() != null ? request.note().trim() : null);

        return toResponse(orderRepository.save(existing));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatusRequest request) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + id));

        String newStatus = request.status();
        existing.setStatus(newStatus);

        if (existing.getTable() != null) {
            CafeTable table = existing.getTable();
            if ("COMPLETED".equals(newStatus) || "CANCELLED".equals(newStatus)) {
                table.setStatus("AVAILABLE");
                cafeTableRepository.save(table);
            } else if ("PENDING".equals(newStatus) || "CONFIRMED".equals(newStatus)) {
                table.setStatus("OCCUPIED");
                cafeTableRepository.save(table);
            }
        }

        return toResponse(orderRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu gọi món có id: " + id));
        if ("COMPLETED".equals(existing.getStatus())) {
            throw new BadRequestException("Không thể xóa phiếu gọi món đã hoàn thành");
        }
        if (existing.getTable() != null) {
            CafeTable table = existing.getTable();
            table.setStatus("AVAILABLE");
            cafeTableRepository.save(table);
        }
        orderRepository.delete(existing);
    }

    /**
     * Lab 05: Nhận sự kiện thanh toán thành công từ Payment Service qua RabbitMQ:
     * - Chống xử lý trùng lặp bằng bảng processed_events (Idempotency)
     * - Tự động cập nhật trạng thái đơn sang COMPLETED và giải phóng bàn sang AVAILABLE
     */
    @Transactional
    public void completeOrderFromPayment(PaymentCompletedEvent event) {
        if (event == null || event.eventId() == null || event.orderId() == null) {
            log.warn("[LỖI DỮ LIỆU] PaymentCompletedEvent không hợp lệ: {}", event);
            return;
        }
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("[IDEMPOTENCY] Bỏ qua sự kiện thanh toán đã xử lý: eventId={}", event.eventId());
            return;
        }

        Order order = orderRepository.findById(event.orderId()).orElse(null);
        if (order == null) {
            log.warn("Không tìm thấy phiếu gọi món #{} để hoàn tất sau thanh toán", event.orderId());
            return;
        }

        order.setStatus("COMPLETED");
        if (order.getTable() != null) {
            CafeTable table = order.getTable();
            table.setStatus("AVAILABLE");
            cafeTableRepository.save(table);
        }
        orderRepository.save(order);
        processedEventRepository.save(new ProcessedEvent(event.eventId()));
        log.info("OrderService - Đã tự động chuyển đơn #{} sang COMPLETED và mở bàn sau khi thanh toán #{}",
                order.getId(), event.paymentId());
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        order.getId(),
                        item.getMenuItemId(),
                        item.getMenuItemName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubTotal(),
                        item.getNote()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getTable() != null ? order.getTable().getId() : null,
                order.getTable() != null ? order.getTable().getTableNumber() : null,
                order.getCustomerName(),
                order.getOrderTime(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getNote(),
                itemResponses
        );
    }
}
