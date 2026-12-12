package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQConfig;
import com.example.orderservice.dto.OrderCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Producer gửi sự kiện đơn hàng mới sang Menu Service qua DirectExchange (Lab 04 - Câu D).
 */
@Component
public class OrderEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public OrderEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderCreated(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_CREATED_ROUTING_KEY,
                event
        );
        System.out.println("OrderEventProducer - Đã gửi OrderCreatedEvent cho đơn #" + event.orderId()
                + " -> exchange=" + RabbitMQConfig.ORDER_EXCHANGE
                + ", routingKey=" + RabbitMQConfig.ORDER_CREATED_ROUTING_KEY);
    }
}
