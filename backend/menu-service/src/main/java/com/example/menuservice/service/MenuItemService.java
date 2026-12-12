package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemRequest;
import com.example.menuservice.dto.MenuItemResponse;
import com.example.menuservice.dto.OrderCreatedEvent;
import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.exception.BadRequestException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository repository;
    private final CategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository repository, CategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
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
            System.err.println("[LỖI DỮ LIỆU] OrderCreatedEvent không hợp lệ, bỏ qua: " + event);
            return;
        }

        for (OrderCreatedEvent.OrderItemEvent itemEvent : event.items()) {
            if (itemEvent == null || itemEvent.menuItemId() == null
                    || itemEvent.quantity() == null || itemEvent.quantity() <= 0) {
                System.err.println("[LỖI DỮ LIỆU] Chi tiết món không hợp lệ trong đơn #"
                        + event.orderId() + ": " + itemEvent);
                continue;
            }

            MenuItem menuItem = repository.findById(itemEvent.menuItemId()).orElse(null);
            if (menuItem == null) {
                System.err.println("[LỖI DỮ LIỆU] Không tìm thấy món id=" + itemEvent.menuItemId()
                        + " trong menu_db cho đơn #" + event.orderId());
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

            System.out.println("MenuService - Đã cập nhật món '" + menuItem.getName()
                    + "' (Đơn #" + event.orderId() + "): tồn " + currentStock + " -> " + newStock
                    + ", đã bán=" + menuItem.getSoldCount());
        }
    }
}
