package com.dinogo.dino.salesanalysis.service;

public record AiSalesAnalysisResult(
        String aiSummary,
        String couponSummary,
        String riskSummary,
        String aiRecommendation
) {
}
