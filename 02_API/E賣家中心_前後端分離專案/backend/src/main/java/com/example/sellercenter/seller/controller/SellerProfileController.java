package com.example.sellercenter.seller.controller;

import com.example.sellercenter.common.CurrentUser;
import com.example.sellercenter.seller.dto.request.SellerProfileUpdateRequest;
import com.example.sellercenter.seller.dto.response.SellerProfileResponse;
import com.example.sellercenter.seller.service.SellerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/profile")
public class SellerProfileController {

    private final SellerService sellerService;

    public SellerProfileController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @GetMapping
    public SellerProfileResponse getProfile() {
        return sellerService.getMyProfile(CurrentUser.memberId());
    }

    @PutMapping
    public SellerProfileResponse updateProfile(@Valid @RequestBody SellerProfileUpdateRequest request) {
        return sellerService.updateMyProfile(CurrentUser.memberId(), request);
    }
}

