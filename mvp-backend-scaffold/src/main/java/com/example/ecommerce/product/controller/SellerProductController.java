package com.example.ecommerce.product.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.product.dto.request.ProductCreateRequest;
import com.example.ecommerce.product.dto.request.ProductSkuRequest;
import com.example.ecommerce.product.dto.request.ProductStatusRequest;
import com.example.ecommerce.product.dto.request.ProductUpdateRequest;
import com.example.ecommerce.product.dto.response.ProductDetailResponse;
import com.example.ecommerce.product.service.SellerProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/products")
@RequiredArgsConstructor
public class SellerProductController {
    private final SellerProductService sellerProductService;

    @PostMapping
    public ApiResponse<ProductDetailResponse> create(LoginMember loginMember, @Valid @RequestBody ProductCreateRequest request) {
        return ApiResponse.ok(sellerProductService.create(loginMember.sellerId(), request));
    }

    @PutMapping("/{productId}")
    public ApiResponse<ProductDetailResponse> update(LoginMember loginMember, @PathVariable Long productId, @Valid @RequestBody ProductUpdateRequest request) {
        return ApiResponse.ok(sellerProductService.update(loginMember.sellerId(), productId, request));
    }

    @PatchMapping("/{productId}/status")
    public ApiResponse<Void> updateStatus(LoginMember loginMember, @PathVariable Long productId, @Valid @RequestBody ProductStatusRequest request) {
        sellerProductService.updateStatus(loginMember.sellerId(), productId, request);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{productId}/skus")
    public ApiResponse<Void> addSku(LoginMember loginMember, @PathVariable Long productId, @Valid @RequestBody ProductSkuRequest request) {
        sellerProductService.addSku(loginMember.sellerId(), productId, request);
        return ApiResponse.ok(null);
    }
}

