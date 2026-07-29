package com.example.ecommerce.seller.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.seller.dto.request.UpdateSellerProfileRequest;
import com.example.ecommerce.seller.dto.response.SellerProfileResponse;
import com.example.ecommerce.seller.service.SellerProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/profile")
@RequiredArgsConstructor
public class SellerProfileController {
    private final SellerProfileService sellerProfileService;

    @GetMapping
    public ApiResponse<SellerProfileResponse> getProfile(LoginMember loginMember) {
        return ApiResponse.ok(sellerProfileService.getProfile(loginMember.sellerId()));
    }

    @PutMapping
    public ApiResponse<SellerProfileResponse> updateProfile(LoginMember loginMember, @Valid @RequestBody UpdateSellerProfileRequest request) {
        return ApiResponse.ok(sellerProfileService.updateProfile(loginMember.sellerId(), request));
    }
}

