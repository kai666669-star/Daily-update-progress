package com.example.ecommerce.seller.dto.response;

import java.time.LocalDateTime;

public record CouponUsageResponse(
        Long memberId,
        Boolean used,
        LocalDateTime usedAt
) {
}

