package com.example.ecommerce.support.service;

import com.example.ecommerce.support.dto.request.NotificationRequest;
import com.example.ecommerce.support.dto.response.NotificationResponse;

import java.util.List;

public interface NotificationService {
    List<NotificationResponse> list(Long memberId, String role);

    void markAsRead(Long memberId, Long notificationId);

    void sendSystemNotification(NotificationRequest request);
}

