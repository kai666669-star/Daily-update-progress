package com.example.ecommerce.member.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Email String email,
        @NotBlank String name,
        @Size(min = 8) String password,
        @NotBlank String phone
) {
}

