package com.example.ecommerce.seller.service;

import com.example.ecommerce.seller.dto.response.SellerDashboardResponse;

public interface SellerDashboardService {
    SellerDashboardResponse getDashboard(Long sellerId);
}

