package com.example.inventory_service.consumer;

import com.example.inventory_service.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    @KafkaListener(
            topics = "order-created",
            groupId = "inventory-group"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        System.out.println("========== ORDER EVENT RECEIVED ==========");

        System.out.println("Event ID   : " + event.eventId());
        System.out.println("Order ID   : " + event.orderId());
        System.out.println("Product ID : " + event.productId());
        System.out.println("Quantity   : " + event.quantity());
        System.out.println("Status     : " + event.status());
        System.out.println("Created At : " + event.createdAt());

        System.out.println("==========================================");
    }
}
