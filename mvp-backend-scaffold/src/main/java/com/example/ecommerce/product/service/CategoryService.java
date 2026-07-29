package com.example.ecommerce.product.service;

import com.example.ecommerce.product.dto.response.OptionResponse;

import java.util.List;

public interface CategoryService {
    List<OptionResponse> list();
}

