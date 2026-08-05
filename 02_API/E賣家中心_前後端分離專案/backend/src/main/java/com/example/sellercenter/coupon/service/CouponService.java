package com.example.sellercenter.coupon.service;

import com.example.sellercenter.coupon.dto.request.CouponCreateRequest;
import com.example.sellercenter.coupon.dto.request.CouponUpdateRequest;
import com.example.sellercenter.coupon.dto.response.CouponDetailResponse;
import com.example.sellercenter.coupon.dto.response.CouponListResponse;
import com.example.sellercenter.coupon.entity.Coupon;
import com.example.sellercenter.coupon.repository.CouponRepository;
import com.example.sellercenter.seller.entity.Seller;
import com.example.sellercenter.seller.service.SellerService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final SellerService sellerService;

    public CouponService(CouponRepository couponRepository, SellerService sellerService) {
        this.couponRepository = couponRepository;
        this.sellerService = sellerService;
    }

    @Transactional(readOnly = true)
    public List<CouponListResponse> listMyCoupons(Long memberId) {
        Seller seller = sellerService.findByMemberId(memberId);
        return couponRepository.findBySellerId(seller.getSellerId())
                .stream()
                .map(CouponListResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponDetailResponse getMyCoupon(Long memberId, Long couponId) {
        Seller seller = sellerService.findByMemberId(memberId);
        return CouponDetailResponse.from(findByCouponIdAndSellerId(couponId, seller.getSellerId()));
    }

    @Transactional
    public CouponDetailResponse createCoupon(Long memberId, CouponCreateRequest request) {
        Seller seller = sellerService.findByMemberId(memberId);
        validateDateRange(request.getStartAt(), request.getEndAt());
        if (couponRepository.existsByCode(request.getCode())) {
            throw new IllegalStateException("優惠券代碼已存在");
        }

        Coupon coupon = new Coupon();
        coupon.setSellerId(seller.getSellerId());
        coupon.setName(request.getName());
        coupon.setCode(request.getCode());
        coupon.setDiscountAmount(request.getDiscountAmount());
        coupon.setMinSpend(request.getMinSpend());
        coupon.setQuantity(request.getQuantity());
        coupon.setEnabled(true);
        coupon.setStartAt(request.getStartAt());
        coupon.setEndAt(request.getEndAt());
        coupon.setCreatedAt(LocalDateTime.now());
        coupon.setUpdatedAt(LocalDateTime.now());

        return CouponDetailResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public CouponDetailResponse updateCoupon(Long memberId, Long couponId, CouponUpdateRequest request) {
        Seller seller = sellerService.findByMemberId(memberId);
        validateDateRange(request.getStartAt(), request.getEndAt());

        Coupon coupon = findByCouponIdAndSellerId(couponId, seller.getSellerId());
        coupon.setName(request.getName());
        coupon.setDiscountAmount(request.getDiscountAmount());
        coupon.setMinSpend(request.getMinSpend());
        coupon.setQuantity(request.getQuantity());
        coupon.setStartAt(request.getStartAt());
        coupon.setEndAt(request.getEndAt());
        coupon.setUpdatedAt(LocalDateTime.now());

        return CouponDetailResponse.from(coupon);
    }

    @Transactional
    public CouponDetailResponse disableCoupon(Long memberId, Long couponId) {
        Seller seller = sellerService.findByMemberId(memberId);
        Coupon coupon = findByCouponIdAndSellerId(couponId, seller.getSellerId());
        coupon.setEnabled(false);
        coupon.setUpdatedAt(LocalDateTime.now());
        return CouponDetailResponse.from(coupon);
    }

    public Coupon findById(Long couponId) {
        return couponRepository.findById(couponId)
                .orElseThrow(() -> new IllegalArgumentException("找不到優惠券"));
    }

    private Coupon findByCouponIdAndSellerId(Long couponId, Long sellerId) {
        return couponRepository.findByCouponIdAndSellerId(couponId, sellerId)
                .orElseThrow(() -> new IllegalArgumentException("找不到此商家的優惠券"));
    }

    private void validateDateRange(LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt.isAfter(endAt)) {
            throw new IllegalArgumentException("開始時間不可晚於結束時間");
        }
    }
}

