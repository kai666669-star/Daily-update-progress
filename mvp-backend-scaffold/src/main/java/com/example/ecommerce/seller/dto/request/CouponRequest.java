package com.example.ecommerce.seller.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponRequest(
        String name,
        String code,
        BigDecimal discountAmount,
        BigDecimal minimumAmount,
        LocalDateTime startAt,
        LocalDateTime endAt
) {
}

