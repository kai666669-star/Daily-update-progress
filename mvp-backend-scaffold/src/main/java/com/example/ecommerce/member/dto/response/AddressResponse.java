package com.example.ecommerce.member.dto.response;

public record AddressResponse(
        Long addressId,
        String recipientName,
        String phone,
        String city,
        String district,
        String street,
        Boolean defaultAddress
) {
}

