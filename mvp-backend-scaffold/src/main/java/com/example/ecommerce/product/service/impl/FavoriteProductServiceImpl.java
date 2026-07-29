package com.example.ecommerce.product.service.impl;

import com.example.ecommerce.product.service.FavoriteProductService;
import org.springframework.stereotype.Service;

@Service
public class FavoriteProductServiceImpl implements FavoriteProductService {
    @Override
    public void favorite(Long memberId, Long productId) {
        throw new UnsupportedOperationException("TODO: add product to member favorite list");
    }

    @Override
    public void unfavorite(Long memberId, Long productId) {
        throw new UnsupportedOperationException("TODO: remove product from member favorite list");
    }
}

