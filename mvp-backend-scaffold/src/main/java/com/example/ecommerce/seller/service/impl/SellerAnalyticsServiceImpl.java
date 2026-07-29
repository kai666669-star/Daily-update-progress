package com.example.ecommerce.seller.service.impl;

import com.example.ecommerce.seller.dto.response.SalesAnalyticsResponse;
import com.example.ecommerce.seller.service.SellerAnalyticsService;
import org.springframework.stereotype.Service;

@Service
public class SellerAnalyticsServiceImpl implements SellerAnalyticsService {
    @Override
    public SalesAnalyticsResponse getSalesAnalytics(Long sellerId) {
        throw new UnsupportedOperationException("TODO: query daily revenue trend, order trend, and top products");
    }
}

