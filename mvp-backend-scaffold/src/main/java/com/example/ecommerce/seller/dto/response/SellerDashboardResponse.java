package com.example.ecommerce.seller.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record SellerDashboardResponse(
        BigDecimal revenue,
        Integer orderCount,
        Integer pendingShipmentCount,
        Integer productCount,
        Integer couponUsageCount,
        List<String> topProducts
) {
}

