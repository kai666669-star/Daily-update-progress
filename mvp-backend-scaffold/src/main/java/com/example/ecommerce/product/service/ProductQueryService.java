package com.example.ecommerce.product.service;

import com.example.ecommerce.product.dto.request.ProductSearchRequest;
import com.example.ecommerce.product.dto.response.ProductDetailResponse;
import com.example.ecommerce.product.dto.response.ProductListItemResponse;

import java.util.List;

public interface ProductQueryService {
    List<ProductListItemResponse> search(ProductSearchRequest request);

    ProductDetailResponse detail(Long productId);

    List<ProductListItemResponse> popular();
}

