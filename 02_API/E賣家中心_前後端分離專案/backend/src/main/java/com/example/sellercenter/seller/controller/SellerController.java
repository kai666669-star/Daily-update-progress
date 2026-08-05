package com.example.sellercenter.seller.controller;

import com.example.sellercenter.common.CurrentUser;
import com.example.sellercenter.seller.dto.request.SellerApplyRequest;
import com.example.sellercenter.seller.dto.response.SellerProfileResponse;
import com.example.sellercenter.seller.service.SellerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @PostMapping("/apply")
    public SellerProfileResponse applySeller(@Valid @RequestBody SellerApplyRequest request) {
        return sellerService.applySeller(CurrentUser.memberId(), request);
    }
}

