package com.example.ecommerce.seller.dto.response;

import java.math.BigDecimal;

public record CouponResponse(
        Long couponId,
        String name,
        String code,
        BigDecimal discountAmount,
        BigDecimal minimumAmount,
        String status,
        Integer usageCount
) {
}

