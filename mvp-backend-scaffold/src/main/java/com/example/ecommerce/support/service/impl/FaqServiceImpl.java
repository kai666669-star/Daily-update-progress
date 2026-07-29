package com.example.ecommerce.support.service.impl;

import com.example.ecommerce.support.dto.response.FaqResponse;
import com.example.ecommerce.support.service.FaqService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FaqServiceImpl implements FaqService {
    @Override
    public List<FaqResponse> list(String module) {
        throw new UnsupportedOperationException("TODO: query FAQ by module");
    }
}

