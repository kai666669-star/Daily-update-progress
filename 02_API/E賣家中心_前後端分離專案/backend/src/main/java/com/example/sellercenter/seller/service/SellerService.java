package com.example.sellercenter.seller.service;

import com.example.sellercenter.seller.dto.request.SellerApplyRequest;
import com.example.sellercenter.seller.dto.request.SellerProfileUpdateRequest;
import com.example.sellercenter.seller.dto.response.SellerProfileResponse;
import com.example.sellercenter.seller.entity.Seller;
import com.example.sellercenter.seller.repository.SellerRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerService {

    private final SellerRepository sellerRepository;

    public SellerService(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    @Transactional
    public SellerProfileResponse applySeller(Long memberId, SellerApplyRequest request) {
        if (sellerRepository.existsByMemberId(memberId)) {
            throw new IllegalStateException("會員已經是商家");
        }

        Seller seller = new Seller();
        seller.setMemberId(memberId);
        seller.setShopName(request.getShopName());
        seller.setDescription(request.getDescription());
        seller.setContactEmail(request.getContactEmail());
        seller.setContactPhone(request.getContactPhone());
        seller.setStatus("ACTIVE");
        seller.setCreatedAt(LocalDateTime.now());
        seller.setUpdatedAt(LocalDateTime.now());

        return SellerProfileResponse.from(sellerRepository.save(seller));
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse getMyProfile(Long memberId) {
        return SellerProfileResponse.from(findByMemberId(memberId));
    }

    @Transactional
    public SellerProfileResponse updateMyProfile(Long memberId, SellerProfileUpdateRequest request) {
        Seller seller = findByMemberId(memberId);
        seller.setShopName(request.getShopName());
        seller.setDescription(request.getDescription());
        seller.setContactEmail(request.getContactEmail());
        seller.setContactPhone(request.getContactPhone());
        seller.setUpdatedAt(LocalDateTime.now());
        return SellerProfileResponse.from(seller);
    }

    public Seller findByMemberId(Long memberId) {
        return sellerRepository.findByMemberId(memberId)
                .orElseThrow(() -> new IllegalArgumentException("找不到商家資料"));
    }
}

