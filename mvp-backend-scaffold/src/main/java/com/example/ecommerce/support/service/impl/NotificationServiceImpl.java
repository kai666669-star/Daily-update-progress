package com.example.ecommerce.support.service.impl;

import com.example.ecommerce.support.dto.request.NotificationRequest;
import com.example.ecommerce.support.dto.response.NotificationResponse;
import com.example.ecommerce.support.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Override
    public List<NotificationResponse> list(Long memberId, String role) {
        throw new UnsupportedOperationException("TODO: query personal and system notifications by role");
    }

    @Override
    public void markAsRead(Long memberId, Long notificationId) {
        throw new UnsupportedOperationException("TODO: verify notification ownership then mark as read");
    }

    @Override
    public void sendSystemNotification(NotificationRequest request) {
        throw new UnsupportedOperationException("TODO: create buyer/seller/all system notification");
    }
}

