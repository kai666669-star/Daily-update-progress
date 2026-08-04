package com.dinogo.dino.controller;

import com.dinogo.dino.domain.CartItem;
import com.dinogo.dino.domain.OrderRequest;
import com.dinogo.dino.domain.OrderResponse;
import com.dinogo.dino.domain.Product;
import com.dinogo.dino.service.ShopService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/products")
    public List<Product> products() {
        return shopService.getProducts();
    }

    @GetMapping("/products/{productId}")
    public Product product(@PathVariable Long productId) {
        return shopService.getProductById(productId);
    }

    @PostMapping("/cart")
    public List<CartItem> addToCart(@RequestParam Long productId, @RequestParam Integer quantity) {
        shopService.addToCart(productId, quantity);
        return shopService.getCart();
    }

    @GetMapping("/cart")
    public List<CartItem> cart() {
        return shopService.getCart();
    }

    @PostMapping("/checkout")
    public OrderResponse checkout(@RequestBody OrderRequest request) {
        return shopService.checkout(request);
    }
}
