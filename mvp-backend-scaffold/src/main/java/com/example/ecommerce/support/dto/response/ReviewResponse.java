package com.example.ecommerce.support.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long reviewId,
        Long productId,
        Long memberId,
        Integer rating,
        String content,
        LocalDateTime createdAt
) {
}

