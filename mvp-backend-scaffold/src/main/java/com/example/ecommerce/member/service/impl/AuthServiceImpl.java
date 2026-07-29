package com.example.ecommerce.member.service.impl;

import com.example.ecommerce.member.dto.request.LoginRequest;
import com.example.ecommerce.member.dto.request.RegisterRequest;
import com.example.ecommerce.member.dto.response.LoginResponse;
import com.example.ecommerce.member.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public Long register(RegisterRequest request) {
        throw new UnsupportedOperationException("TODO: create member and save encrypted password");
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        throw new UnsupportedOperationException("TODO: verify password and return JWT");
    }
}

