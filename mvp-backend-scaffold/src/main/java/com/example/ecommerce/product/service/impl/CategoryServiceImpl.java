package com.example.ecommerce.product.service.impl;

import com.example.ecommerce.product.dto.response.OptionResponse;
import com.example.ecommerce.product.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Override
    public List<OptionResponse> list() {
        throw new UnsupportedOperationException("TODO: query active categories");
    }
}

