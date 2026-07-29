package com.example.ecommerce.product.service.impl;

import com.example.ecommerce.product.dto.request.ProductCreateRequest;
import com.example.ecommerce.product.dto.request.ProductSkuRequest;
import com.example.ecommerce.product.dto.request.ProductStatusRequest;
import com.example.ecommerce.product.dto.request.ProductUpdateRequest;
import com.example.ecommerce.product.dto.response.ProductDetailResponse;
import com.example.ecommerce.product.service.SellerProductService;
import org.springframework.stereotype.Service;

@Service
public class SellerProductServiceImpl implements SellerProductService {
    @Override
    public ProductDetailResponse create(Long sellerId, ProductCreateRequest request) {
        throw new UnsupportedOperationException("TODO: create product and SKUs for seller");
    }

    @Override
    public ProductDetailResponse update(Long sellerId, Long productId, ProductUpdateRequest request) {
        throw new UnsupportedOperationException("TODO: verify seller ownership then update product");
    }

    @Override
    public void updateStatus(Long sellerId, Long productId, ProductStatusRequest request) {
        throw new UnsupportedOperationException("TODO: verify seller ownership then update product status");
    }

    @Override
    public void addSku(Long sellerId, Long productId, ProductSkuRequest request) {
        throw new UnsupportedOperationException("TODO: verify seller ownership then add SKU");
    }
}

