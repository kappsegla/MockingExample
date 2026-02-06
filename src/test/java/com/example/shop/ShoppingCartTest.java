package com.example.shop;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ShoppingCartTest {

    ShoppingCart shoppingCart;

    Product product;

    @Test
    void addProductToShoppingCart(){
        shoppingCart = new ShoppingCart();
        product = new Product();

        shoppingCart.addProduct(product);

        assertThat(shoppingCart.getProducts()).hasSize(1);
    }

    @Test
    void removeProductFromShoppingCart() {
        shoppingCart = new ShoppingCart();
        product = new Product();

        shoppingCart.addProduct(product);
        assertThat(shoppingCart.getProducts()).hasSize(1);

        shoppingCart.removeProduct(product);
        assertThat(shoppingCart.getProducts()).isEmpty();
    }

    @Test
    void calculateTotalPriceCorrectly() {
        shoppingCart = new ShoppingCart();
        product = new Product();
        Product product2 = new Product();

        assertThat(shoppingCart.getTotalPrice()).isEqualTo(45);
    }
}
