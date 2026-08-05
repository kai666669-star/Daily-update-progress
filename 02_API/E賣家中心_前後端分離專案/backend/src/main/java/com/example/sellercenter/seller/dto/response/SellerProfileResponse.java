package com.example.sellercenter.seller.dto.response;

import com.example.sellercenter.seller.entity.Seller;

public class SellerProfileResponse {

    private Long sellerId;
    private Long memberId;
    private String shopName;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String status;

    public static SellerProfileResponse from(Seller seller) {
        SellerProfileResponse response = new SellerProfileResponse();
        response.sellerId = seller.getSellerId();
        response.memberId = seller.getMemberId();
        response.shopName = seller.getShopName();
        response.description = seller.getDescription();
        response.contactEmail = seller.getContactEmail();
        response.contactPhone = seller.getContactPhone();
        response.status = seller.getStatus();
        return response;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getShopName() {
        return shopName;
    }

    public String getDescription() {
        return description;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getStatus() {
        return status;
    }
}

