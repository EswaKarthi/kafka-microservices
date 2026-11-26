package com.example.order_service.dto;

import java.time.LocalDateTime;

public record OrderResponse(

        String orderId,
        String productId,
        Integer quantity,
        String status,
        LocalDateTime createdAt

) {
}
