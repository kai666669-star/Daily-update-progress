package com.example.ecommerce.seller.dto.response;

public record SellerProfileResponse(
        Long sellerId,
        String shopName,
        String logoUrl,
        String description,
        Boolean open
) {
}

