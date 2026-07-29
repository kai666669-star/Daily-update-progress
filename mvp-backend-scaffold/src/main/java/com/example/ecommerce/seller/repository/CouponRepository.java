package com.example.ecommerce.seller.repository;

import com.example.ecommerce.seller.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
}

