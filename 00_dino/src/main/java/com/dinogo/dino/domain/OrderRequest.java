package com.dinogo.dino.domain;

import java.util.List;

public record OrderRequest(List<CartItem> items) {
}
