package com.dinogo.dino.domain;

import java.util.List;

public record OrderResponse(
        String orderId,
        double total,
        List<CartItem> items
) {
}
