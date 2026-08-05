package com.example.sellercenter.coupon.dto.response;

import com.example.sellercenter.coupon.entity.Coupon;
import java.time.LocalDateTime;

public class CouponDetailResponse {

    private Long couponId;
    private Long sellerId;
    private String name;
    private String code;
    private Integer discountAmount;
    private Integer minSpend;
    private Integer quantity;
    private Boolean enabled;
    private LocalDateTime startAt;
    private LocalDateTime endAt;

    public static CouponDetailResponse from(Coupon coupon) {
        CouponDetailResponse response = new CouponDetailResponse();
        response.couponId = coupon.getCouponId();
        response.sellerId = coupon.getSellerId();
        response.name = coupon.getName();
        response.code = coupon.getCode();
        response.discountAmount = coupon.getDiscountAmount();
        response.minSpend = coupon.getMinSpend();
        response.quantity = coupon.getQuantity();
        response.enabled = coupon.getEnabled();
        response.startAt = coupon.getStartAt();
        response.endAt = coupon.getEndAt();
        return response;
    }

    public Long getCouponId() {
        return couponId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public Integer getDiscountAmount() {
        return discountAmount;
    }

    public Integer getMinSpend() {
        return minSpend;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }
}

