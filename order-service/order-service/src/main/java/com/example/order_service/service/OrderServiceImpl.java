package com.example.order_service.service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.entity.Order;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.kafkaProducer.OrderEventProducer;
import com.example.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletionException;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderEventProducer orderEventProducer) {

        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
    }

    @Override
    public OrderResponse createOrder(OrderRequest request) {

        // 1. Generate Order ID
        String orderId = "ORD-" + UUID.randomUUID();

        // 2. Create Order Entity
        Order order = Order.builder()
                .orderId(orderId)
                .productId(request.productId())
                .quantity(request.quantity())
                .status("CREATED")
                .build();

        // 3. Save Order in PostgreSQL
        Order savedOrder = orderRepository.save(order);

        // 4. Create Kafka Event
        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                savedOrder.getOrderId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt()
        );

        // 5. Publish Event to Kafka
        try {

            var result = orderEventProducer
                    .publishOrderCreatedEvent(event)
                    .join();

            System.out.println(
                    "Kafka event published successfully. " +
                            "Topic: " + result.getRecordMetadata().topic() +
                            ", Partition: " + result.getRecordMetadata().partition() +
                            ", Offset: " + result.getRecordMetadata().offset()
            );

        } catch (CompletionException exception) {

            throw new IllegalStateException(
                    "Order saved but Kafka event publishing failed",
                    exception.getCause()
            );
        }

        // 6. Return Response
        return new OrderResponse(
                savedOrder.getOrderId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt()
        );
    }
}
