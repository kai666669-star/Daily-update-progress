package com.example.ecommerce.cart.dto.request;

import java.util.List;

public record CheckoutPreviewRequest(
        List<Long> cartItemIds,
        Long addressId,
        Long couponId
) {
}

