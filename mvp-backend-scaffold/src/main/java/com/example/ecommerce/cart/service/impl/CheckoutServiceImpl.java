package com.example.ecommerce.cart.service.impl;

import com.example.ecommerce.cart.dto.request.CheckoutPreviewRequest;
import com.example.ecommerce.cart.dto.request.CheckoutRequest;
import com.example.ecommerce.cart.dto.response.CheckoutPreviewResponse;
import com.example.ecommerce.cart.service.CheckoutService;
import org.springframework.stereotype.Service;

@Service
public class CheckoutServiceImpl implements CheckoutService {
    @Override
    public CheckoutPreviewResponse preview(Long memberId, CheckoutPreviewRequest request) {
        throw new UnsupportedOperationException("TODO: verify address/coupon and calculate amount");
    }

    @Override
    public Long checkout(Long memberId, CheckoutRequest request) {
        throw new UnsupportedOperationException("TODO: call order creation and clear cart");
    }
}

