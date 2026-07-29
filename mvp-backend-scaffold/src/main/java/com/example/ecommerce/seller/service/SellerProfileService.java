package com.example.ecommerce.seller.service;

import com.example.ecommerce.seller.dto.request.UpdateSellerProfileRequest;
import com.example.ecommerce.seller.dto.response.SellerProfileResponse;

public interface SellerProfileService {
    SellerProfileResponse getProfile(Long sellerId);

    SellerProfileResponse updateProfile(Long sellerId, UpdateSellerProfileRequest request);
}

