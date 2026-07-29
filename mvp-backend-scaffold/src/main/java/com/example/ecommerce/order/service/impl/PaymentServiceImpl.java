package com.example.ecommerce.order.service.impl;

import com.example.ecommerce.order.dto.request.SimulatePaymentRequest;
import com.example.ecommerce.order.dto.response.PaymentResponse;
import com.example.ecommerce.order.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {
    @Override
    @Transactional
    public PaymentResponse simulate(Long memberId, Long orderId, SimulatePaymentRequest request) {
        throw new UnsupportedOperationException("TODO: simulate payment and update payment/order status");
    }
}

