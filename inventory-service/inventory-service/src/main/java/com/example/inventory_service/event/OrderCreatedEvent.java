package com.example.inventory_service.event;

import java.time.LocalDateTime;

public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String productId,
        Integer quantity,
        String status,
        LocalDateTime createdAt
) {}
