package com.example.sellercenter.coupon.controller;

import com.example.sellercenter.common.CurrentUser;
import com.example.sellercenter.coupon.dto.response.MemberCouponResponse;
import com.example.sellercenter.coupon.service.MemberCouponService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members/me/coupons")
public class MemberCouponController {

    private final MemberCouponService memberCouponService;

    public MemberCouponController(MemberCouponService memberCouponService) {
        this.memberCouponService = memberCouponService;
    }

    @GetMapping
    public List<MemberCouponResponse> listMyCoupons() {
        return memberCouponService.listMyCoupons(CurrentUser.memberId());
    }

    @PostMapping("/{couponId}/claim")
    public MemberCouponResponse claimCoupon(@PathVariable Long couponId) {
        return memberCouponService.claimCoupon(CurrentUser.memberId(), couponId);
    }
}

