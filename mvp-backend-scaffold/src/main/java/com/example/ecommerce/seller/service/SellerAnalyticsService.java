package com.example.ecommerce.seller.service;

import com.example.ecommerce.seller.dto.response.SalesAnalyticsResponse;

public interface SellerAnalyticsService {
    SalesAnalyticsResponse getSalesAnalytics(Long sellerId);
}

