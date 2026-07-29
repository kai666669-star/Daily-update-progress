package com.example.ecommerce.cart.dto.response;

import java.math.BigDecimal;

public record CheckoutPreviewResponse(
        BigDecimal productAmount,
        BigDecimal discountAmount,
        BigDecimal shippingFee,
        BigDecimal finalAmount
) {
}

