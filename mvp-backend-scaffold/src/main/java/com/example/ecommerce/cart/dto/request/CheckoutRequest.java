package com.example.ecommerce.cart.dto.request;

import java.util.List;

public record CheckoutRequest(
        List<Long> cartItemIds,
        Long addressId,
        Long couponId,
        Long paymentMethodId,
        String note
) {
}

