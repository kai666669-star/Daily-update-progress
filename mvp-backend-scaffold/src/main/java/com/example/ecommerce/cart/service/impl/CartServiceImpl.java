package com.example.ecommerce.cart.service.impl;

import com.example.ecommerce.cart.dto.request.AddCartItemRequest;
import com.example.ecommerce.cart.dto.request.UpdateCartItemRequest;
import com.example.ecommerce.cart.dto.response.CartResponse;
import com.example.ecommerce.cart.service.CartService;
import org.springframework.stereotype.Service;

@Service
public class CartServiceImpl implements CartService {
    @Override
    public CartResponse getCart(Long memberId) {
        throw new UnsupportedOperationException("TODO: query cart items and calculate totals");
    }

    @Override
    public CartResponse addItem(Long memberId, AddCartItemRequest request) {
        throw new UnsupportedOperationException("TODO: add item or increase quantity if exists");
    }

    @Override
    public CartResponse updateItem(Long memberId, Long cartItemId, UpdateCartItemRequest request) {
        throw new UnsupportedOperationException("TODO: verify ownership then update quantity");
    }

    @Override
    public CartResponse removeItem(Long memberId, Long cartItemId) {
        throw new UnsupportedOperationException("TODO: verify ownership then remove item");
    }
}

