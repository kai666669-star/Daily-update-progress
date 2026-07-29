package com.example.ecommerce.cart.controller;

import com.example.ecommerce.cart.dto.request.CheckoutPreviewRequest;
import com.example.ecommerce.cart.dto.request.CheckoutRequest;
import com.example.ecommerce.cart.dto.response.CheckoutPreviewResponse;
import com.example.ecommerce.cart.service.CheckoutService;
import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {
    private final CheckoutService checkoutService;

    @PostMapping("/preview")
    public ApiResponse<CheckoutPreviewResponse> preview(LoginMember loginMember, @Valid @RequestBody CheckoutPreviewRequest request) {
        return ApiResponse.ok(checkoutService.preview(loginMember.memberId(), request));
    }

    @PostMapping
    public ApiResponse<Long> checkout(LoginMember loginMember, @Valid @RequestBody CheckoutRequest request) {
        return ApiResponse.ok(checkoutService.checkout(loginMember.memberId(), request));
    }
}

