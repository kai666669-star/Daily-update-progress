package com.dinogo.dino.salesanalysis.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesAnalysisSourceData(
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal revenueAmount,
        Integer orderCount,
        Integer productCount,
        Integer usedCouponCount,
        String topProductSummary,
        String couponSummary,
        String riskSummary
) {
}
