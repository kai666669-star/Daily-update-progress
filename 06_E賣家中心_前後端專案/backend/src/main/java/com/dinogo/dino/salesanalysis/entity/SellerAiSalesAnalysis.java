package com.dinogo.dino.salesanalysis.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(schema = "seller", name = "SellerAiSalesAnalysis")
public class SellerAiSalesAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "analysis_id")
    private Long analysisId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "analysis_period_start")
    private LocalDate analysisPeriodStart;

    @Column(name = "analysis_period_end")
    private LocalDate analysisPeriodEnd;

    @Column(name = "revenue_amount")
    private BigDecimal revenueAmount;

    @Column(name = "order_count")
    private Integer orderCount;

    @Column(name = "product_count")
    private Integer productCount;

    @Column(name = "used_coupon_count")
    private Integer usedCouponCount;

    @Column(name = "top_product_summary")
    private String topProductSummary;

    @Column(name = "coupon_summary")
    private String couponSummary;

    @Column(name = "risk_summary")
    private String riskSummary;

    @Column(name = "ai_summary")
    private String aiSummary;

    @Column(name = "ai_recommendation")
    private String aiRecommendation;

    @Column(name = "model_name")
    private String modelName;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    public Long getAnalysisId() {
        return analysisId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public LocalDate getAnalysisPeriodStart() {
        return analysisPeriodStart;
    }

    public void setAnalysisPeriodStart(LocalDate analysisPeriodStart) {
        this.analysisPeriodStart = analysisPeriodStart;
    }

    public LocalDate getAnalysisPeriodEnd() {
        return analysisPeriodEnd;
    }

    public void setAnalysisPeriodEnd(LocalDate analysisPeriodEnd) {
        this.analysisPeriodEnd = analysisPeriodEnd;
    }

    public BigDecimal getRevenueAmount() {
        return revenueAmount;
    }

    public void setRevenueAmount(BigDecimal revenueAmount) {
        this.revenueAmount = revenueAmount;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public Integer getProductCount() {
        return productCount;
    }

    public void setProductCount(Integer productCount) {
        this.productCount = productCount;
    }

    public Integer getUsedCouponCount() {
        return usedCouponCount;
    }

    public void setUsedCouponCount(Integer usedCouponCount) {
        this.usedCouponCount = usedCouponCount;
    }

    public String getTopProductSummary() {
        return topProductSummary;
    }

    public void setTopProductSummary(String topProductSummary) {
        this.topProductSummary = topProductSummary;
    }

    public String getCouponSummary() {
        return couponSummary;
    }

    public void setCouponSummary(String couponSummary) {
        this.couponSummary = couponSummary;
    }

    public String getRiskSummary() {
        return riskSummary;
    }

    public void setRiskSummary(String riskSummary) {
        this.riskSummary = riskSummary;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public String getAiRecommendation() {
        return aiRecommendation;
    }

    public void setAiRecommendation(String aiRecommendation) {
        this.aiRecommendation = aiRecommendation;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
