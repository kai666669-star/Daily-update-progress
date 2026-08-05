package com.example.sellercenter.coupon.repository;

import com.example.sellercenter.coupon.entity.MemberCoupon;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberCouponRepository extends JpaRepository<MemberCoupon, Long> {

    List<MemberCoupon> findByMemberId(Long memberId);

    boolean existsByMemberIdAndCouponId(Long memberId, Long couponId);
}

