package com.dinogo.dino.service;

import com.dinogo.dino.domain.CartItem;
import com.dinogo.dino.domain.OrderRequest;
import com.dinogo.dino.domain.OrderResponse;
import com.dinogo.dino.domain.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ShopService {

    private final List<Product> catalog = List.of(
            new Product(1L, "DINO 旗艦耳機", "高音質藍牙耳機，適合通勤與工作", 1890.0, "Audio",
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=600&q=80"),
            new Product(2L, "DINO 智慧手錶", "健康追蹤與通知整合的智能穿戴裝置", 2590.0, "Wearable",
                    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80"),
            new Product(3L, "DINO 行動電源", "10000mAh 快速充電行動電源", 990.0, "Power",
                    "https://images.unsplash.com/photo-1586953208448-b95a79798f07?auto=format&fit=crop&w=600&q=80"),
            new Product(4L, "DINO 鋼琴鍵盤", "適合入門者的 61 鍵電鋼琴", 3990.0, "Music",
                    "https://images.unsplash.com/photo-1511379938547-c1f69419868d?auto=format&fit=crop&w=600&q=80"));

    private final Map<Long, Integer> cart = new LinkedHashMap<>();

    public List<Product> getProducts() {
        return catalog;
    }

    public Product getProductById(Long productId) {
        return catalog.stream()
                .filter(product -> product.id().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("找不到商品：" + productId));
    }

    public void addToCart(Long productId, Integer quantity) {
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        int normalizedQty = quantity == null || quantity < 1 ? 1 : quantity;
        cart.put(productId, cart.getOrDefault(productId, 0) + normalizedQty);
    }

    public List<CartItem> getCart() {
        return cart.entrySet().stream()
                .map(entry -> new CartItem(entry.getKey(), entry.getValue()))
                .toList();
    }

    public OrderResponse checkout(OrderRequest request) {
        List<CartItem> items = request.items() == null ? List.of() : request.items();
        double total = 0;
        for (CartItem item : items) {
            Product product = getProductById(item.productId());
            total += product.price() * item.quantity();
        }

        cart.clear();
        return new OrderResponse(UUID.randomUUID().toString(), total, items);
    }
}
