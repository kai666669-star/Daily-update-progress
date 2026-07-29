package com.example.ecommerce.product.service;

public interface FavoriteProductService {
    void favorite(Long memberId, Long productId);

    void unfavorite(Long memberId, Long productId);
}

