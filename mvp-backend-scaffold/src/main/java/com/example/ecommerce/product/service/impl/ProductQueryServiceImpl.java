package com.example.ecommerce.product.service.impl;

import com.example.ecommerce.product.dto.request.ProductSearchRequest;
import com.example.ecommerce.product.dto.response.ProductDetailResponse;
import com.example.ecommerce.product.dto.response.ProductListItemResponse;
import com.example.ecommerce.product.service.ProductQueryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductQueryServiceImpl implements ProductQueryService {
    @Override
    public List<ProductListItemResponse> search(ProductSearchRequest request) {
        throw new UnsupportedOperationException("TODO: search products by keyword/category/brand");
    }

    @Override
    public ProductDetailResponse detail(Long productId) {
        throw new UnsupportedOperationException("TODO: query product detail with SKUs and review count");
    }

    @Override
    public List<ProductListItemResponse> popular() {
        throw new UnsupportedOperationException("TODO: query popular products");
    }
}

