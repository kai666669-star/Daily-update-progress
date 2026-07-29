package com.example.ecommerce.cart.service;

import com.example.ecommerce.cart.dto.request.CheckoutPreviewRequest;
import com.example.ecommerce.cart.dto.request.CheckoutRequest;
import com.example.ecommerce.cart.dto.response.CheckoutPreviewResponse;

public interface CheckoutService {
    CheckoutPreviewResponse preview(Long memberId, CheckoutPreviewRequest request);

    Long checkout(Long memberId, CheckoutRequest request);
}

