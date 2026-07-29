package com.example.ecommerce.order.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long orderItemId,
        String productNameSnapshot,
        String skuSnapshot,
        BigDecimal priceSnapshot,
        Integer quantity,
        BigDecimal subtotal
) {
}

