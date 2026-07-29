package com.example.ecommerce.common.security;

import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {
    public String createToken(Long memberId, String role) {
        return "replace-with-real-jwt";
    }

    public LoginMember parseToken(String token) {
        throw new UnsupportedOperationException("TODO: parse JWT and return LoginMember");
    }
}

