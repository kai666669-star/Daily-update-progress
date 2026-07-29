package com.example.ecommerce.order.dto.request;

import java.util.List;

public record CreateOrderRequest(
        List<Long> cartItemIds,
        Long addressId,
        Long couponId,
        Long paymentMethodId,
        String note
) {
}

