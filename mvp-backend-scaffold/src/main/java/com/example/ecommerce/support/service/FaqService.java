package com.example.ecommerce.support.service;

import com.example.ecommerce.support.dto.response.FaqResponse;

import java.util.List;

public interface FaqService {
    List<FaqResponse> list(String module);
}

