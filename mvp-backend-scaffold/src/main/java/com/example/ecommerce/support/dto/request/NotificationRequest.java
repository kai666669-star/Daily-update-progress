package com.example.ecommerce.support.dto.request;

import jakarta.validation.constraints.NotBlank;

public record NotificationRequest(
        @NotBlank String targetType,
        Long memberId,
        @NotBlank String title,
        @NotBlank String content
) {
}

