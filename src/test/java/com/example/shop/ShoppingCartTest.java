package com.example.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShoppingCartTest {

    ShoppingCart shoppingCart;

    Product product;

    @Test
    void addProductToShoppingCart(){
        shoppingCart = new ShoppingCart();
        product = new Product();

        shoppingCart.add(product);

        assertThat(shoppingCart.getProducts()).hasSize(1);

    }


}
