package com.example.ecommerce.order.dto.response;

public record PaymentResponse(
        Long paymentId,
        Long orderId,
        String paymentStatus,
        String orderStatus
) {
}

