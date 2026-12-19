package com.example.orderservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Câu C (Lab 04): Hàng đợi gửi Email (Default Exchange)
    public static final String QUEUE_NAME = "email.queue";

    // Câu D (Lab 04): Order Service -> Menu Service
    public static final String ORDER_EXCHANGE = "cafe.order.exchange";
    public static final String MENU_ORDER_QUEUE = "menu.order.created.queue";
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";

    // Lab 05: Payment Service -> Order Service (hoàn thành đơn & mở bàn)
    public static final String PAYMENT_EXCHANGE = "cafe.payment.exchange";
    public static final String ORDER_PAYMENT_QUEUE = "order.payment.completed.queue";
    public static final String PAYMENT_COMPLETED_ROUTING_KEY = "payment.completed";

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

    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(PAYMENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderPaymentQueue() {
        return new Queue(ORDER_PAYMENT_QUEUE, true);
    }

    @Bean
    public Binding orderPaymentBinding(Queue orderPaymentQueue, TopicExchange paymentExchange) {
        return BindingBuilder.bind(orderPaymentQueue)
                .to(paymentExchange)
                .with(PAYMENT_COMPLETED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
