package com.example.ecommerce.order.service;

import com.example.ecommerce.order.dto.request.CreateOrderRequest;
import com.example.ecommerce.order.dto.response.OrderDetailResponse;
import com.example.ecommerce.order.dto.response.OrderListItemResponse;

import java.util.List;

public interface BuyerOrderService {
    Long createOrder(Long memberId, CreateOrderRequest request);

    List<OrderListItemResponse> listMyOrders(Long memberId);

    OrderDetailResponse getMyOrder(Long memberId, Long orderId);

    void cancelPendingOrder(Long memberId, Long orderId);
}

