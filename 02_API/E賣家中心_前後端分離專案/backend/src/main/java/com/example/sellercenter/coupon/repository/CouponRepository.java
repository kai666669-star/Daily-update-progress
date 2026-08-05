package com.example.sellercenter.coupon.repository;

import com.example.sellercenter.coupon.entity.Coupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    List<Coupon> findBySellerId(Long sellerId);

    Optional<Coupon> findByCouponIdAndSellerId(Long couponId, Long sellerId);

    boolean existsByCode(String code);
}

