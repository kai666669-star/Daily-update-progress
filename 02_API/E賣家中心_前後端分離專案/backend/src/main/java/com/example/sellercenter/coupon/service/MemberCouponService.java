package com.example.sellercenter.coupon.service;

import com.example.sellercenter.coupon.dto.response.MemberCouponResponse;
import com.example.sellercenter.coupon.entity.Coupon;
import com.example.sellercenter.coupon.entity.MemberCoupon;
import com.example.sellercenter.coupon.repository.MemberCouponRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberCouponService {

    private final MemberCouponRepository memberCouponRepository;
    private final CouponService couponService;

    public MemberCouponService(MemberCouponRepository memberCouponRepository, CouponService couponService) {
        this.memberCouponRepository = memberCouponRepository;
        this.couponService = couponService;
    }

    @Transactional(readOnly = true)
    public List<MemberCouponResponse> listMyCoupons(Long memberId) {
        return memberCouponRepository.findByMemberId(memberId)
                .stream()
                .map(memberCoupon -> {
                    Coupon coupon = couponService.findById(memberCoupon.getCouponId());
                    return MemberCouponResponse.from(memberCoupon, coupon);
                })
                .toList();
    }

    @Transactional
    public MemberCouponResponse claimCoupon(Long memberId, Long couponId) {
        Coupon coupon = couponService.findById(couponId);
        LocalDateTime now = LocalDateTime.now();

        if (!Boolean.TRUE.equals(coupon.getEnabled())) {
            throw new IllegalStateException("優惠券已停用");
        }
        if (now.isBefore(coupon.getStartAt()) || now.isAfter(coupon.getEndAt())) {
            throw new IllegalStateException("優惠券不在可領取期間");
        }
        if (coupon.getQuantity() <= 0) {
            throw new IllegalStateException("優惠券數量不足");
        }
        if (memberCouponRepository.existsByMemberIdAndCouponId(memberId, couponId)) {
            throw new IllegalStateException("會員已領取過此優惠券");
        }

        coupon.setQuantity(coupon.getQuantity() - 1);

        MemberCoupon memberCoupon = new MemberCoupon();
        memberCoupon.setMemberId(memberId);
        memberCoupon.setCouponId(couponId);
        memberCoupon.setUsed(false);
        memberCoupon.setClaimedAt(now);

        return MemberCouponResponse.from(memberCouponRepository.save(memberCoupon), coupon);
    }
}

