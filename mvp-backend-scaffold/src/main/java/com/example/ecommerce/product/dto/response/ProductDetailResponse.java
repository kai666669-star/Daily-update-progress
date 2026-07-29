package com.example.ecommerce.product.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailResponse(
        Long productId,
        String name,
        String description,
        String categoryName,
        String brandName,
        BigDecimal price,
        List<ProductSkuResponse> skus,
        Integer reviewCount
) {
}

