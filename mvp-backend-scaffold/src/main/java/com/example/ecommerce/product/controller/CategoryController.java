package com.example.ecommerce.product.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.product.dto.response.OptionResponse;
import com.example.ecommerce.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<List<OptionResponse>> list() {
        return ApiResponse.ok(categoryService.list());
    }
}

