package com.example.ecommerce.seller.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.seller.dto.request.CouponRequest;
import com.example.ecommerce.seller.dto.response.CouponResponse;
import com.example.ecommerce.seller.dto.response.CouponUsageResponse;
import com.example.ecommerce.seller.service.SellerCouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seller/coupons")
@RequiredArgsConstructor
public class SellerCouponController {
    private final SellerCouponService sellerCouponService;

    @PostMapping
    public ApiResponse<CouponResponse> create(LoginMember loginMember, @Valid @RequestBody CouponRequest request) {
        return ApiResponse.ok(sellerCouponService.create(loginMember.sellerId(), request));
    }

    @PutMapping("/{couponId}")
    public ApiResponse<CouponResponse> update(LoginMember loginMember, @PathVariable Long couponId, @Valid @RequestBody CouponRequest request) {
        return ApiResponse.ok(sellerCouponService.update(loginMember.sellerId(), couponId, request));
    }

    @PatchMapping("/{couponId}/disable")
    public ApiResponse<Void> disable(LoginMember loginMember, @PathVariable Long couponId) {
        sellerCouponService.disable(loginMember.sellerId(), couponId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/{couponId}/usages")
    public ApiResponse<List<CouponUsageResponse>> usages(LoginMember loginMember, @PathVariable Long couponId) {
        return ApiResponse.ok(sellerCouponService.usages(loginMember.sellerId(), couponId));
    }
}

