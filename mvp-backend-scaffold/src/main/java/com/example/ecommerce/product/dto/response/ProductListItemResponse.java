package com.example.ecommerce.product.dto.response;

import java.math.BigDecimal;

public record ProductListItemResponse(
        Long productId,
        String name,
        String imageUrl,
        BigDecimal price,
        Integer reviewCount,
        Boolean favorite
) {
}

