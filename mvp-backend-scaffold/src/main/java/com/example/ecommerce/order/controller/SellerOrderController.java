package com.example.ecommerce.order.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.order.dto.request.UpdateOrderStatusRequest;
import com.example.ecommerce.order.dto.response.OrderDetailResponse;
import com.example.ecommerce.order.dto.response.OrderListItemResponse;
import com.example.ecommerce.order.service.SellerOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seller/orders")
@RequiredArgsConstructor
public class SellerOrderController {
    private final SellerOrderService sellerOrderService;

    @GetMapping
    public ApiResponse<List<OrderListItemResponse>> list(LoginMember loginMember, @RequestParam(required = false) String status) {
        return ApiResponse.ok(sellerOrderService.listSellerOrders(loginMember.sellerId(), status));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderDetailResponse> detail(LoginMember loginMember, @PathVariable Long orderId) {
        return ApiResponse.ok(sellerOrderService.getSellerOrder(loginMember.sellerId(), orderId));
    }

    @PatchMapping("/{orderId}/status")
    public ApiResponse<Void> updateStatus(LoginMember loginMember, @PathVariable Long orderId, @Valid @RequestBody UpdateOrderStatusRequest request) {
        sellerOrderService.updateStatus(loginMember.sellerId(), orderId, request);
        return ApiResponse.ok(null);
    }
}

