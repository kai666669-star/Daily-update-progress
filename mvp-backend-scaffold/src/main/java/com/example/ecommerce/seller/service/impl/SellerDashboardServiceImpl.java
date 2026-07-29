package com.example.ecommerce.seller.service.impl;

import com.example.ecommerce.seller.dto.response.SellerDashboardResponse;
import com.example.ecommerce.seller.service.SellerDashboardService;
import org.springframework.stereotype.Service;

@Service
public class SellerDashboardServiceImpl implements SellerDashboardService {
    @Override
    public SellerDashboardResponse getDashboard(Long sellerId) {
        throw new UnsupportedOperationException("TODO: calculate revenue/orders/pending shipments/products/coupons/top products");
    }
}

