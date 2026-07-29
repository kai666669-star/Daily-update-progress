package com.example.ecommerce.support.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.support.dto.request.ReviewRequest;
import com.example.ecommerce.support.dto.response.ReviewResponse;
import com.example.ecommerce.support.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("/api/products/{productId}/reviews")
    public ApiResponse<ReviewResponse> create(LoginMember loginMember, @PathVariable Long productId, @Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok(reviewService.create(loginMember.memberId(), productId, request));
    }

    @PutMapping("/api/reviews/{reviewId}")
    public ApiResponse<ReviewResponse> update(LoginMember loginMember, @PathVariable Long reviewId, @Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok(reviewService.update(loginMember.memberId(), reviewId, request));
    }

    @DeleteMapping("/api/reviews/{reviewId}")
    public ApiResponse<Void> delete(LoginMember loginMember, @PathVariable Long reviewId) {
        reviewService.delete(loginMember.memberId(), reviewId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/api/products/{productId}/reviews")
    public ApiResponse<List<ReviewResponse>> list(@PathVariable Long productId) {
        return ApiResponse.ok(reviewService.listByProduct(productId));
    }
}

