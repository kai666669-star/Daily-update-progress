package com.example.ecommerce.seller.service.impl;

import com.example.ecommerce.seller.dto.request.CouponRequest;
import com.example.ecommerce.seller.dto.response.CouponResponse;
import com.example.ecommerce.seller.dto.response.CouponUsageResponse;
import com.example.ecommerce.seller.service.SellerCouponService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SellerCouponServiceImpl implements SellerCouponService {
    @Override
    public CouponResponse create(Long sellerId, CouponRequest request) {
        throw new UnsupportedOperationException("TODO: create store-wide coupon");
    }

    @Override
    public CouponResponse update(Long sellerId, Long couponId, CouponRequest request) {
        throw new UnsupportedOperationException("TODO: verify seller ownership then update coupon");
    }

    @Override
    public void disable(Long sellerId, Long couponId) {
        throw new UnsupportedOperationException("TODO: verify seller ownership then disable coupon");
    }

    @Override
    public List<CouponUsageResponse> usages(Long sellerId, Long couponId) {
        throw new UnsupportedOperationException("TODO: query coupon usage records");
    }
}

