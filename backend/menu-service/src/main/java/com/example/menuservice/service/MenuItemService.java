package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemRequest;
import com.example.menuservice.dto.MenuItemResponse;
import com.example.menuservice.dto.OrderCreatedEvent;
import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.entity.ProcessedEvent;
import com.example.menuservice.exception.BadRequestException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemRepository;
import com.example.menuservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuItemService {

    private static final Logger log = LoggerFactory.getLogger(MenuItemService.class);

    private final MenuItemRepository repository;
    private final CategoryRepository categoryRepository;
    private final ProcessedEventRepository processedEventRepository;

    public MenuItemService(
            MenuItemRepository repository,
            CategoryRepository categoryRepository,
            ProcessedEventRepository processedEventRepository
    ) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.processedEventRepository = processedEventRepository;
    }

    private MenuItemResponse toResponse(MenuItem item) {
        Category category = item.getCategory();
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.getAvailable(),
                item.getStockQuantity() == null ? 50 : item.getStockQuantity(),
                item.getSoldCount() == null ? 0 : item.getSoldCount(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName()
        );
    }

    private MenuItem findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món: " + id));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BadRequestException("Danh mục không tồn tại: " + categoryId));
    }

    public List<MenuItemResponse> getAll(Long categoryId) {
        List<MenuItem> items = categoryId == null
                ? repository.findAll()
                : repository.findByCategoryId(categoryId);
        return items.stream()
                .map(this::toResponse)
                .toList();
    }

    public MenuItemResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    private void apply(MenuItem item, MenuItemRequest request) {
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setImageUrl(request.imageUrl());
        item.setCategory(findCategory(request.categoryId()));
        if (request.stockQuantity() != null) {
            item.setStockQuantity(request.stockQuantity());
        }
    }

    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        MenuItem item = new MenuItem();
        apply(item, request);
        item.setAvailable(request.available() == null ? Boolean.TRUE : request.available());
        if (item.getStockQuantity() == null) {
            item.setStockQuantity(50);
        }
        item.setSoldCount(0);
        return toResponse(repository.save(item));
    }

    @Transactional
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = findEntity(id);
        apply(item, request);
        if (request.available() != null) {
            item.setAvailable(request.available());
        }
        return toResponse(repository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    /**
     * Xử lý sự kiện đơn hàng mới nhận từ Order Service qua RabbitMQ (Lab 04 - Câu D):
     * - Kiểm tra tính hợp lệ của dữ liệu trước khi xử lý
     * - Trừ số lượng tồn (stockQuantity), tăng lượt bán (soldCount)
     * - Tự động đánh dấu tạm hết (available = false) nếu tồn về 0
     */
    @Transactional
    public void processOrderCreated(OrderCreatedEvent event) {
        if (event == null || event.orderId() == null || event.items() == null || event.items().isEmpty()) {
            log.warn("[LỖI DỮ LIỆU] OrderCreatedEvent không hợp lệ, bỏ qua: {}", event);
            return;
        }

        String eventId = (event.eventId() != null && !event.eventId().isBlank())
                ? event.eventId()
                : "ORD-" + event.orderId();
        if (processedEventRepository.existsById(eventId)) {
            log.info("[IDEMPOTENCY] Bỏ qua sự kiện đơn hàng đã xử lý trước đó: eventId={}", eventId);
            return;
        }

        for (OrderCreatedEvent.OrderItemEvent itemEvent : event.items()) {
            if (itemEvent == null || itemEvent.menuItemId() == null
                    || itemEvent.quantity() == null || itemEvent.quantity() <= 0) {
                log.warn("[LỖI DỮ LIỆU] Chi tiết món không hợp lệ trong đơn #{}: {}", event.orderId(), itemEvent);
                continue;
            }

            MenuItem menuItem = repository.findById(itemEvent.menuItemId()).orElse(null);
            if (menuItem == null) {
                log.warn("[LỖI DỮ LIỆU] Không tìm thấy món id={} trong menu_db cho đơn #{}",
                        itemEvent.menuItemId(), event.orderId());
                continue;
            }

            int currentStock = menuItem.getStockQuantity() == null ? 50 : menuItem.getStockQuantity();
            int currentSold = menuItem.getSoldCount() == null ? 0 : menuItem.getSoldCount();
            int newStock = Math.max(0, currentStock - itemEvent.quantity());

            menuItem.setStockQuantity(newStock);
            menuItem.setSoldCount(currentSold + itemEvent.quantity());
            if (newStock == 0) {
                menuItem.setAvailable(false);
            }
            repository.save(menuItem);

            log.info("MenuService - Cập nhật món '{}' (Đơn #{}): tồn {} -> {}, đã bán={}",
                    menuItem.getName(), event.orderId(), currentStock, newStock, menuItem.getSoldCount());
        }

        processedEventRepository.save(new ProcessedEvent(eventId));
    }
}
