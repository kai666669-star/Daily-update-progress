package com.example.ecommerce.common.security;

public record LoginMember(
        Long memberId,
        String role,
        Long sellerId
) {
}

