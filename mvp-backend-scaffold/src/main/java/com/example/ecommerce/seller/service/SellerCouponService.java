package com.example.ecommerce.seller.service;

import com.example.ecommerce.seller.dto.request.CouponRequest;
import com.example.ecommerce.seller.dto.response.CouponResponse;
import com.example.ecommerce.seller.dto.response.CouponUsageResponse;

import java.util.List;

public interface SellerCouponService {
    CouponResponse create(Long sellerId, CouponRequest request);

    CouponResponse update(Long sellerId, Long couponId, CouponRequest request);

    void disable(Long sellerId, Long couponId);

    List<CouponUsageResponse> usages(Long sellerId, Long couponId);
}

