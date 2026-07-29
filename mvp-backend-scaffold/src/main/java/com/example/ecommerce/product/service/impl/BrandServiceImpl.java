package com.example.ecommerce.product.service.impl;

import com.example.ecommerce.product.dto.response.OptionResponse;
import com.example.ecommerce.product.service.BrandService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandServiceImpl implements BrandService {
    @Override
    public List<OptionResponse> list() {
        throw new UnsupportedOperationException("TODO: query active brands");
    }
}

