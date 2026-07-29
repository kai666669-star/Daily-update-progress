package com.example.ecommerce.cart.dto.request;

import jakarta.validation.constraints.Min;

public record UpdateCartItemRequest(
        @Min(1) Integer quantity
) {
}

