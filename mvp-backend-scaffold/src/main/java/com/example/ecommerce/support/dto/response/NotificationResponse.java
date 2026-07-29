package com.example.ecommerce.support.dto.response;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long notificationId,
        String title,
        String content,
        Boolean read,
        LocalDateTime createdAt
) {
}

