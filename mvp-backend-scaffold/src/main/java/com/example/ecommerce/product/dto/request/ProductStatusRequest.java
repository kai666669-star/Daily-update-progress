package com.example.ecommerce.product.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ProductStatusRequest(
        @NotBlank String status
) {
}

