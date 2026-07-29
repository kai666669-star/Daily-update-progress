package com.example.ecommerce.product.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ProductSkuRequest(
        @NotBlank String specName,
        @NotBlank String specValue,
        @Min(0) Integer stock
) {
}

