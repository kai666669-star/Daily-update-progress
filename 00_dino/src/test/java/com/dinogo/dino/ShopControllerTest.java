package com.dinogo.dino;

import com.dinogo.dino.domain.OrderRequest;
import com.dinogo.dino.service.ShopService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShopControllerTest {

    private final ShopService shopService = new ShopService();

    @Test
    void shouldExposeCatalog() {
        assertThat(shopService.getProducts()).isNotEmpty();
    }

    @Test
    void shouldCheckoutAndReturnTotal() {
        shopService.addToCart(1L, 2);
        var response = shopService.checkout(new OrderRequest(shopService.getCart()));

        assertThat(response.total()).isEqualTo(3780.0);
        assertThat(response.orderId()).isNotBlank();
    }
}
