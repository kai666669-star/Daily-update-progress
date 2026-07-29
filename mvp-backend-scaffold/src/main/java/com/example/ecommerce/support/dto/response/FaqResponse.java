package com.example.ecommerce.support.dto.response;

public record FaqResponse(
        Long faqId,
        String module,
        String question,
        String answer
) {
}

