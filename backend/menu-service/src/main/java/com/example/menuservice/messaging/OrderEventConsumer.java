package com.example.menuservice.messaging;

import com.example.menuservice.config.RabbitMQConfig;
import com.example.menuservice.dto.OrderCreatedEvent;
import com.example.menuservice.service.MenuItemService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumer tại Menu Service lắng nghe sự kiện đơn hàng mới từ Order Service (Lab 04 - Câu D).
 */
@Component
public class OrderEventConsumer {

    private final MenuItemService menuItemService;

    public OrderEventConsumer(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @RabbitListener(queues = RabbitMQConfig.MENU_ORDER_QUEUE)
    public void handleOrderCreated(OrderCreatedEvent event) {
        System.out.println("MenuService Consumer - Nhận OrderCreatedEvent: " + event);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        menuItemService.processOrderCreated(event);
    }
}
