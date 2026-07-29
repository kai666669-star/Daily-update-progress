package com.example.ecommerce.support.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.support.dto.request.NotificationRequest;
import com.example.ecommerce.support.dto.response.NotificationResponse;
import com.example.ecommerce.support.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/api/notifications")
    public ApiResponse<List<NotificationResponse>> list(LoginMember loginMember) {
        return ApiResponse.ok(notificationService.list(loginMember.memberId(), loginMember.role()));
    }

    @PatchMapping("/api/notifications/{notificationId}/read")
    public ApiResponse<Void> read(LoginMember loginMember, @PathVariable Long notificationId) {
        notificationService.markAsRead(loginMember.memberId(), notificationId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/api/admin/notifications")
    public ApiResponse<Void> sendSystemNotification(@Valid @RequestBody NotificationRequest request) {
        notificationService.sendSystemNotification(request);
        return ApiResponse.ok(null);
    }
}

