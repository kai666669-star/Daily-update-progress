package com.example.ecommerce.order.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record OrderDetailResponse(
        Long orderId,
        String orderNo,
        String status,
        String recipientSnapshot,
        BigDecimal productAmount,
        BigDecimal discountAmount,
        BigDecimal shippingFee,
        BigDecimal finalAmount,
        List<OrderItemResponse> items
) {
}

