package com.example.ecommerce.support.service;

import com.example.ecommerce.support.dto.request.ReviewRequest;
import com.example.ecommerce.support.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    ReviewResponse create(Long memberId, Long productId, ReviewRequest request);

    ReviewResponse update(Long memberId, Long reviewId, ReviewRequest request);

    void delete(Long memberId, Long reviewId);

    List<ReviewResponse> listByProduct(Long productId);
}

