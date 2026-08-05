package com.example.sellercenter.coupon.controller;

import com.example.sellercenter.common.CurrentUser;
import com.example.sellercenter.coupon.dto.request.CouponCreateRequest;
import com.example.sellercenter.coupon.dto.request.CouponUpdateRequest;
import com.example.sellercenter.coupon.dto.response.CouponDetailResponse;
import com.example.sellercenter.coupon.dto.response.CouponListResponse;
import com.example.sellercenter.coupon.service.CouponService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/coupons")
public class SellerCouponController {

    private final CouponService couponService;

    public SellerCouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping
    public List<CouponListResponse> listMyCoupons() {
        return couponService.listMyCoupons(CurrentUser.memberId());
    }

    @GetMapping("/{couponId}")
    public CouponDetailResponse getMyCoupon(@PathVariable Long couponId) {
        return couponService.getMyCoupon(CurrentUser.memberId(), couponId);
    }

    @PostMapping
    public CouponDetailResponse createCoupon(@Valid @RequestBody CouponCreateRequest request) {
        return couponService.createCoupon(CurrentUser.memberId(), request);
    }

    @PutMapping("/{couponId}")
    public CouponDetailResponse updateCoupon(
            @PathVariable Long couponId,
            @Valid @RequestBody CouponUpdateRequest request
    ) {
        return couponService.updateCoupon(CurrentUser.memberId(), couponId, request);
    }

    @PatchMapping("/{couponId}/disable")
    public CouponDetailResponse disableCoupon(@PathVariable Long couponId) {
        return couponService.disableCoupon(CurrentUser.memberId(), couponId);
    }
}

