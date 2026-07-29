package com.example.ecommerce.seller.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateSellerProfileRequest(
        @NotBlank String shopName,
        String logoUrl,
        String description,
        Boolean open
) {
}

