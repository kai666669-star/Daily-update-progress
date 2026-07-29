package com.example.ecommerce.seller.dto.response;

import java.util.List;

public record SalesAnalyticsResponse(
        List<String> dailyRevenueTrend,
        List<String> dailyOrderTrend,
        List<String> topProducts
) {
}

