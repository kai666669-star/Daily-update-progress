package com.example.ecommerce.member.dto.request;

import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        String oldPassword,
        @Size(min = 8) String newPassword
) {
}

