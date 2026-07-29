package com.example.ecommerce.order.service.impl;

import com.example.ecommerce.order.dto.request.CreateOrderRequest;
import com.example.ecommerce.order.dto.response.OrderDetailResponse;
import com.example.ecommerce.order.dto.response.OrderListItemResponse;
import com.example.ecommerce.order.service.BuyerOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuyerOrderServiceImpl implements BuyerOrderService {
    @Override
    @Transactional
    public Long createOrder(Long memberId, CreateOrderRequest request) {
        throw new UnsupportedOperationException("TODO: validate SKU/stock/address, recalculate amount, create order and items in transaction");
    }

    @Override
    public List<OrderListItemResponse> listMyOrders(Long memberId) {
        throw new UnsupportedOperationException("TODO: query orders owned by buyer");
    }

    @Override
    public OrderDetailResponse getMyOrder(Long memberId, Long orderId) {
        throw new UnsupportedOperationException("TODO: verify buyer ownership then query order detail");
    }

    @Override
    @Transactional
    public void cancelPendingOrder(Long memberId, Long orderId) {
        throw new UnsupportedOperationException("TODO: verify pending payment order and restore stock");
    }
}

