package com.example.ecommerce.cart.service;

import com.example.ecommerce.cart.dto.request.AddCartItemRequest;
import com.example.ecommerce.cart.dto.request.UpdateCartItemRequest;
import com.example.ecommerce.cart.dto.response.CartResponse;

public interface CartService {
    CartResponse getCart(Long memberId);

    CartResponse addItem(Long memberId, AddCartItemRequest request);

    CartResponse updateItem(Long memberId, Long cartItemId, UpdateCartItemRequest request);

    CartResponse removeItem(Long memberId, Long cartItemId);
}

