package com.example.ecommerce.product.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.product.dto.request.ProductSearchRequest;
import com.example.ecommerce.product.dto.response.ProductDetailResponse;
import com.example.ecommerce.product.dto.response.ProductListItemResponse;
import com.example.ecommerce.product.service.FavoriteProductService;
import com.example.ecommerce.product.service.ProductQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductQueryService productQueryService;
    private final FavoriteProductService favoriteProductService;

    @GetMapping
    public ApiResponse<List<ProductListItemResponse>> search(@ModelAttribute ProductSearchRequest request) {
        return ApiResponse.ok(productQueryService.search(request));
    }

    @GetMapping("/{productId}")
    public ApiResponse<ProductDetailResponse> detail(@PathVariable Long productId) {
        return ApiResponse.ok(productQueryService.detail(productId));
    }

    @GetMapping("/popular")
    public ApiResponse<List<ProductListItemResponse>> popular() {
        return ApiResponse.ok(productQueryService.popular());
    }

    @PostMapping("/{productId}/favorite")
    public ApiResponse<Void> favorite(LoginMember loginMember, @PathVariable Long productId) {
        favoriteProductService.favorite(loginMember.memberId(), productId);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{productId}/favorite")
    public ApiResponse<Void> unfavorite(LoginMember loginMember, @PathVariable Long productId) {
        favoriteProductService.unfavorite(loginMember.memberId(), productId);
        return ApiResponse.ok(null);
    }
}

