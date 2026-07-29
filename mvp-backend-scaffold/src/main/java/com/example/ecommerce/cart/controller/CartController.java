package com.example.ecommerce.cart.controller;

import com.example.ecommerce.cart.dto.request.AddCartItemRequest;
import com.example.ecommerce.cart.dto.request.UpdateCartItemRequest;
import com.example.ecommerce.cart.dto.response.CartResponse;
import com.example.ecommerce.cart.service.CartService;
import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartResponse> getCart(LoginMember loginMember) {
        return ApiResponse.ok(cartService.getCart(loginMember.memberId()));
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> addItem(LoginMember loginMember, @Valid @RequestBody AddCartItemRequest request) {
        return ApiResponse.ok(cartService.addItem(loginMember.memberId(), request));
    }

    @PutMapping("/items/{cartItemId}")
    public ApiResponse<CartResponse> updateItem(LoginMember loginMember, @PathVariable Long cartItemId, @Valid @RequestBody UpdateCartItemRequest request) {
        return ApiResponse.ok(cartService.updateItem(loginMember.memberId(), cartItemId, request));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ApiResponse<CartResponse> removeItem(LoginMember loginMember, @PathVariable Long cartItemId) {
        return ApiResponse.ok(cartService.removeItem(loginMember.memberId(), cartItemId));
    }
}

