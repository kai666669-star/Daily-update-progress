package com.example.ecommerce.member.dto.response;

public record LoginResponse(
        String token,
        Long memberId,
        String role,
        Long sellerId
) {
}

