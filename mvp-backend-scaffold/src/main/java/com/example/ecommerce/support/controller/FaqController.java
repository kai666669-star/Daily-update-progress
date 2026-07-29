package com.example.ecommerce.support.controller;

import com.example.ecommerce.common.api.ApiResponse;
import com.example.ecommerce.support.dto.response.FaqResponse;
import com.example.ecommerce.support.service.FaqService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/faqs")
@RequiredArgsConstructor
public class FaqController {
    private final FaqService faqService;

    @GetMapping
    public ApiResponse<List<FaqResponse>> list(@RequestParam(required = false) String module) {
        return ApiResponse.ok(faqService.list(module));
    }
}

