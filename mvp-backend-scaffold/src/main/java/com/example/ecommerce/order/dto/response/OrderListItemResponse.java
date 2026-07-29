package com.example.ecommerce.order.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderListItemResponse(
        Long orderId,
        String orderNo,
        String status,
        BigDecimal finalAmount,
        LocalDateTime createdAt
) {
}

