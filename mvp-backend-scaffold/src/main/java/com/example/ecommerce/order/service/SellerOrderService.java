package com.example.ecommerce.order.service;

import com.example.ecommerce.order.dto.request.UpdateOrderStatusRequest;
import com.example.ecommerce.order.dto.response.OrderDetailResponse;
import com.example.ecommerce.order.dto.response.OrderListItemResponse;

import java.util.List;

public interface SellerOrderService {
    List<OrderListItemResponse> listSellerOrders(Long sellerId, String status);

    OrderDetailResponse getSellerOrder(Long sellerId, Long orderId);

    void updateStatus(Long sellerId, Long orderId, UpdateOrderStatusRequest request);
}

