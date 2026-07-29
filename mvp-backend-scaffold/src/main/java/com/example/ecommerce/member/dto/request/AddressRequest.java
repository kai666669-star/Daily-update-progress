package com.example.ecommerce.member.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank String recipientName,
        @NotBlank String phone,
        @NotBlank String city,
        @NotBlank String district,
        @NotBlank String street,
        Boolean defaultAddress
) {
}

