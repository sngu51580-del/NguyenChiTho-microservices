package com.example.orderservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Câu C: Hàng đợi gửi Email (sử dụng Default Exchange)
    public static final String QUEUE_NAME = "email.queue";

    // Câu D: Giao tiếp bất đồng bộ Order Service -> Menu Service
    public static final String ORDER_EXCHANGE = "cafe.order.exchange";
    public static final String MENU_ORDER_QUEUE = "menu.order.created.queue";
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";

    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE, true, false);
    }

    @Bean
    public Queue menuOrderQueue() {
        return new Queue(MENU_ORDER_QUEUE, true);
    }

    @Bean
    public Binding menuOrderBinding(Queue menuOrderQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(menuOrderQueue)
                .to(orderExchange)
                .with(ORDER_CREATED_ROUTING_KEY);
    }

    // Chuyển đổi tự động giữa đối tượng Java (Record/DTO) và JSON trong Spring AMQP
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
