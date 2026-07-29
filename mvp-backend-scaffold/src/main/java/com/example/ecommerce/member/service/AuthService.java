package com.example.ecommerce.member.service;

import com.example.ecommerce.member.dto.request.LoginRequest;
import com.example.ecommerce.member.dto.request.RegisterRequest;
import com.example.ecommerce.member.dto.response.LoginResponse;

public interface AuthService {
    Long register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}

