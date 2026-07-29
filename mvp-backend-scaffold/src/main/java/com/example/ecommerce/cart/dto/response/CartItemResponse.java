package com.example.ecommerce.cart.dto.response;

import java.math.BigDecimal;

public record CartItemResponse(
        Long cartItemId,
        Long productId,
        Long productSkuId,
        String productName,
        String imageUrl,
        String spec,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal
) {
}

