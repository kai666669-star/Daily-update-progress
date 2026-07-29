package com.example.ecommerce.product.dto.response;

public record ProductSkuResponse(
        Long skuId,
        String specName,
        String specValue,
        Integer stock
) {
}

