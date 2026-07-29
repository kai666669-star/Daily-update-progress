package com.example.ecommerce.product.service;

import com.example.ecommerce.product.dto.request.ProductCreateRequest;
import com.example.ecommerce.product.dto.request.ProductSkuRequest;
import com.example.ecommerce.product.dto.request.ProductStatusRequest;
import com.example.ecommerce.product.dto.request.ProductUpdateRequest;
import com.example.ecommerce.product.dto.response.ProductDetailResponse;

public interface SellerProductService {
    ProductDetailResponse create(Long sellerId, ProductCreateRequest request);

    ProductDetailResponse update(Long sellerId, Long productId, ProductUpdateRequest request);

    void updateStatus(Long sellerId, Long productId, ProductStatusRequest request);

    void addSku(Long sellerId, Long productId, ProductSkuRequest request);
}

