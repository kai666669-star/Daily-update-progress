package com.example.sellercenter.coupon.dto.response;

import com.example.sellercenter.coupon.entity.Coupon;
import com.example.sellercenter.coupon.entity.MemberCoupon;
import java.time.LocalDateTime;

public class MemberCouponResponse {

    private Long memberCouponId;
    private Long couponId;
    private String couponName;
    private String couponCode;
    private Integer discountAmount;
    private Integer minSpend;
    private Boolean used;
    private LocalDateTime claimedAt;
    private LocalDateTime endAt;

    public static MemberCouponResponse from(MemberCoupon memberCoupon, Coupon coupon) {
        MemberCouponResponse response = new MemberCouponResponse();
        response.memberCouponId = memberCoupon.getMemberCouponId();
        response.couponId = coupon.getCouponId();
        response.couponName = coupon.getName();
        response.couponCode = coupon.getCode();
        response.discountAmount = coupon.getDiscountAmount();
        response.minSpend = coupon.getMinSpend();
        response.used = memberCoupon.getUsed();
        response.claimedAt = memberCoupon.getClaimedAt();
        response.endAt = coupon.getEndAt();
        return response;
    }

    public Long getMemberCouponId() {
        return memberCouponId;
    }

    public Long getCouponId() {
        return couponId;
    }

    public String getCouponName() {
        return couponName;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public Integer getDiscountAmount() {
        return discountAmount;
    }

    public Integer getMinSpend() {
        return minSpend;
    }

    public Boolean getUsed() {
        return used;
    }

    public LocalDateTime getClaimedAt() {
        return claimedAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }
}

