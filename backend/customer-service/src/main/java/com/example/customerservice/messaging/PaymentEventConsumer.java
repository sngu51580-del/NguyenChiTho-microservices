package com.example.customerservice.messaging;

import com.example.customerservice.config.RabbitMQConfig;
import com.example.customerservice.dto.PaymentCompletedEvent;
import com.example.customerservice.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final CustomerService customerService;

    public PaymentEventConsumer(CustomerService customerService) {
        this.customerService = customerService;
    }

    @RabbitListener(queues = RabbitMQConfig.CUSTOMER_PAYMENT_QUEUE)
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("CustomerService Consumer - Nhận PaymentCompletedEvent: eventId={}, orderId={}, customerId={}",
                event != null ? event.eventId() : null,
                event != null ? event.orderId() : null,
                event != null ? event.customerId() : null);
        customerService.processPaymentCompleted(event);
    }
}
