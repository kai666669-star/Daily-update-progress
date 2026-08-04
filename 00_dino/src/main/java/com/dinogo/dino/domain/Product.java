package com.dinogo.dino.domain;

public record Product(
        Long id,
        String name,
        String description,
        double price,
        String category,
        String imageUrl
) {
}
