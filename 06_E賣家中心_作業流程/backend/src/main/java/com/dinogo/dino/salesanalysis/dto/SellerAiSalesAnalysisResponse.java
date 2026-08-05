package com.dinogo.dino.salesanalysis.dto;

import com.dinogo.dino.salesanalysis.entity.SellerAiSalesAnalysis;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SellerAiSalesAnalysisResponse(
        Long analysisId,
        Long sellerId,
        LocalDate analysisPeriodStart,
        LocalDate analysisPeriodEnd,
        BigDecimal revenueAmount,
        Integer orderCount,
        Integer productCount,
        Integer usedCouponCount,
        String topProductSummary,
        String couponSummary,
        String riskSummary,
        String aiSummary,
        String aiRecommendation,
        String modelName,
        LocalDateTime generatedAt
) {
    public static SellerAiSalesAnalysisResponse from(SellerAiSalesAnalysis analysis) {
        return new SellerAiSalesAnalysisResponse(
                analysis.getAnalysisId(),
                analysis.getSellerId(),
                analysis.getAnalysisPeriodStart(),
                analysis.getAnalysisPeriodEnd(),
                analysis.getRevenueAmount(),
                analysis.getOrderCount(),
                analysis.getProductCount(),
                analysis.getUsedCouponCount(),
                analysis.getTopProductSummary(),
                analysis.getCouponSummary(),
                analysis.getRiskSummary(),
                analysis.getAiSummary(),
                analysis.getAiRecommendation(),
                analysis.getModelName(),
                analysis.getGeneratedAt()
        );
    }
}
