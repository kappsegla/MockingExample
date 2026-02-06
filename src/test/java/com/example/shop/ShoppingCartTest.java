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
        product = new Product(10);

        shoppingCart.addProduct(product);

        assertThat(shoppingCart.getProducts()).hasSize(1);
    }

    @Test
    void removeProductFromShoppingCart() {
        shoppingCart = new ShoppingCart();
        product = new Product(10);

        shoppingCart.addProduct(product);
        assertThat(shoppingCart.getProducts()).hasSize(1);

        shoppingCart.removeProduct(product);
        assertThat(shoppingCart.getProducts()).isEmpty();
    }

    @Test
    void calculateTotalPriceCorrectly() {
        shoppingCart = new ShoppingCart();
        product = new Product(10);

        assertThat(shoppingCart.getTotalPrice()).isEqualTo(10);
    }

    @Test
    void discountShouldLowerProductPrice() {
        shoppingCart = new ShoppingCart();
        product = new Product(10);

        shoppingCart.applyDiscountToProduct(product, 25);

        assertThat(product.getPrice()).isEqualTo(7.5);
    }

    @Test
    void discountShouldLowerShoppingCartsTotalPrice() {
        shoppingCart = new ShoppingCart();
        product = new Product(10);
        Product 2 = new Product(10);

        shoppingCart.applyDiscountToCart(25);
        assertThat(shoppingCart.getTotalPrice()).isEqualTo(15);
    }
}
