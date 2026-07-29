package com.example.ecommerce.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ProductCreateRequest(
        @NotBlank String name,
        String description,
        @NotNull Long categoryId,
        @NotNull Long brandId,
        @NotNull BigDecimal price,
        List<ProductSkuRequest> skus
) {
}

