package com.example.ecommerce.support.service.impl;

import com.example.ecommerce.support.dto.request.ReviewRequest;
import com.example.ecommerce.support.dto.response.ReviewResponse;
import com.example.ecommerce.support.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {
    @Override
    public ReviewResponse create(Long memberId, Long productId, ReviewRequest request) {
        throw new UnsupportedOperationException("TODO: create review and notify seller");
    }

    @Override
    public ReviewResponse update(Long memberId, Long reviewId, ReviewRequest request) {
        throw new UnsupportedOperationException("TODO: verify review ownership then update");
    }

    @Override
    public void delete(Long memberId, Long reviewId) {
        throw new UnsupportedOperationException("TODO: verify review ownership then delete");
    }

    @Override
    public List<ReviewResponse> listByProduct(Long productId) {
        throw new UnsupportedOperationException("TODO: query product reviews");
    }
}

