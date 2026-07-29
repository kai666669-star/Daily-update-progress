package com.example.ecommerce.seller.service.impl;

import com.example.ecommerce.seller.dto.request.UpdateSellerProfileRequest;
import com.example.ecommerce.seller.dto.response.SellerProfileResponse;
import com.example.ecommerce.seller.service.SellerProfileService;
import org.springframework.stereotype.Service;

@Service
public class SellerProfileServiceImpl implements SellerProfileService {
    @Override
    public SellerProfileResponse getProfile(Long sellerId) {
        throw new UnsupportedOperationException("TODO: query seller profile by sellerId");
    }

    @Override
    public SellerProfileResponse updateProfile(Long sellerId, UpdateSellerProfileRequest request) {
        throw new UnsupportedOperationException("TODO: update seller profile owned by login seller");
    }
}

