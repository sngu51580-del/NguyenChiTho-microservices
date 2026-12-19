package com.example.menuservice.scheduler;

import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.repository.MenuItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tác vụ định kỳ (@Scheduled - Lab 05): kiểm tra và cảnh báo các món sắp hết suất (stockQuantity <= 5).
 */
@Component
public class LowStockScheduler {

    private static final Logger log = LoggerFactory.getLogger(LowStockScheduler.class);
    private static final int LOW_STOCK_THRESHOLD = 5;

    private final MenuItemRepository menuItemRepository;

    public LowStockScheduler(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @Scheduled(fixedRate = 300000, initialDelay = 15000)
    public void checkLowStockItems() {
        List<MenuItem> lowItems = menuItemRepository.findAll().stream()
                .filter(m -> m.getStockQuantity() != null && m.getStockQuantity() <= LOW_STOCK_THRESHOLD)
                .toList();

        if (lowItems.isEmpty()) {
            log.info("[SCHEDULER] Kiểm tra tồn kho định kỳ: Tất cả món đều đủ số lượng (> {} suất).", LOW_STOCK_THRESHOLD);
        } else {
            for (MenuItem item : lowItems) {
                log.warn("[SCHEDULER - CẢNH BÁO TỒN KHO] Món '{}' (id={}) chỉ còn {} suất!",
                        item.getName(), item.getId(), item.getStockQuantity());
            }
        }
    }
}
