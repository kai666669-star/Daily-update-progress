package com.example.ecommerce.seller.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.seller.dto.response.SalesAnalyticsResponse;
import com.example.ecommerce.seller.dto.response.SellerDashboardResponse;
import com.example.ecommerce.seller.service.SellerAnalyticsService;
import com.example.ecommerce.seller.service.SellerDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
public class SellerDashboardController {
    private final SellerDashboardService sellerDashboardService;
    private final SellerAnalyticsService sellerAnalyticsService;

    @GetMapping("/dashboard")
    public ApiResponse<SellerDashboardResponse> dashboard(LoginMember loginMember) {
        return ApiResponse.ok(sellerDashboardService.getDashboard(loginMember.sellerId()));
    }

    @GetMapping("/analytics/sales")
    public ApiResponse<SalesAnalyticsResponse> sales(LoginMember loginMember) {
        return ApiResponse.ok(sellerAnalyticsService.getSalesAnalytics(loginMember.sellerId()));
    }
}

