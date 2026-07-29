package com.example.ecommerce.order.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.common.security.LoginMember;
import com.example.ecommerce.order.dto.request.SimulatePaymentRequest;
import com.example.ecommerce.order.dto.response.PaymentResponse;
import com.example.ecommerce.order.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/{orderId}/simulate")
    public ApiResponse<PaymentResponse> simulate(LoginMember loginMember, @PathVariable Long orderId, @Valid @RequestBody SimulatePaymentRequest request) {
        return ApiResponse.ok(paymentService.simulate(loginMember.memberId(), orderId, request));
    }
}

