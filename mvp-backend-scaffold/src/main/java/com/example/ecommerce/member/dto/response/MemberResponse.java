package com.example.ecommerce.member.dto.response;

public record MemberResponse(
        Long memberId,
        String email,
        String name,
        String phone,
        String role
) {
}

