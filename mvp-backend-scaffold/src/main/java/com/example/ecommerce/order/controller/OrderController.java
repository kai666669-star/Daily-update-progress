package com.example.ecommerce.order.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.order.dto.request.CreateOrderRequest;
import com.example.ecommerce.order.dto.response.OrderDetailResponse;
import com.example.ecommerce.order.dto.response.OrderListItemResponse;
import com.example.ecommerce.order.service.BuyerOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final BuyerOrderService buyerOrderService;

    @PostMapping
    public ApiResponse<Long> create(LoginMember loginMember, @Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok(buyerOrderService.createOrder(loginMember.memberId(), request));
    }

    @GetMapping("/my")
    public ApiResponse<List<OrderListItemResponse>> myOrders(LoginMember loginMember) {
        return ApiResponse.ok(buyerOrderService.listMyOrders(loginMember.memberId()));
    }

    @GetMapping("/my/{orderId}")
    public ApiResponse<OrderDetailResponse> detail(LoginMember loginMember, @PathVariable Long orderId) {
        return ApiResponse.ok(buyerOrderService.getMyOrder(loginMember.memberId(), orderId));
    }

    @PatchMapping("/my/{orderId}/cancel")
    public ApiResponse<Void> cancel(LoginMember loginMember, @PathVariable Long orderId) {
        buyerOrderService.cancelPendingOrder(loginMember.memberId(), orderId);
        return ApiResponse.ok(null);
    }
}

