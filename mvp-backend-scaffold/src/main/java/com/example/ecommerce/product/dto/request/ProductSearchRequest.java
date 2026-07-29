package com.example.ecommerce.product.dto.request;

public record ProductSearchRequest(
        String keyword,
        Long categoryId,
        Long brandId,
        Integer page,
        Integer size
) {
}

