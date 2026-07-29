package com.example.ecommerce.member.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateMemberRequest(
        @NotBlank String name,
        @NotBlank String phone
) {
}

