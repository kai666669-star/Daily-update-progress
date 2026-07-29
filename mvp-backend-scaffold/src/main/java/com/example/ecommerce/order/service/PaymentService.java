package com.example.ecommerce.order.service;

import com.example.ecommerce.order.dto.request.SimulatePaymentRequest;
import com.example.ecommerce.order.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse simulate(Long memberId, Long orderId, SimulatePaymentRequest request);
}

