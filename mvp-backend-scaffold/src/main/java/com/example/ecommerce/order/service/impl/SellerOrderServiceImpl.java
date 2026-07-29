package com.example.ecommerce.order.service.impl;

import com.example.ecommerce.order.dto.request.UpdateOrderStatusRequest;
import com.example.ecommerce.order.dto.response.OrderDetailResponse;
import com.example.ecommerce.order.dto.response.OrderListItemResponse;
import com.example.ecommerce.order.service.SellerOrderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SellerOrderServiceImpl implements SellerOrderService {
    @Override
    public List<OrderListItemResponse> listSellerOrders(Long sellerId, String status) {
        throw new UnsupportedOperationException("TODO: query orders owned by seller, optional status filter");
    }

    @Override
    public OrderDetailResponse getSellerOrder(Long sellerId, Long orderId) {
        throw new UnsupportedOperationException("TODO: verify seller ownership then query order detail");
    }

    @Override
    public void updateStatus(Long sellerId, Long orderId, UpdateOrderStatusRequest request) {
        throw new UnsupportedOperationException("TODO: verify seller ownership and legal status transition");
    }
}

