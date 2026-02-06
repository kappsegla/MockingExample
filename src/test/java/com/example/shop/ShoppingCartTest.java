package com.example.shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ShoppingCartTest {

    ShoppingCart shoppingCart;
    Product product;

    private static final BigDecimal PRODUCT_PRICE = BigDecimal.valueOf(10);

    @BeforeEach
    void startup(){
        shoppingCart = new ShoppingCart();
        product = new Product(PRODUCT_PRICE);
        shoppingCart.addProduct(product);
    }

    /**
     * Since all tests need a shopping cart that contains a product the flow is
     * initialized in startup (BeforeEach).
     */
    @Test
    void addProductToShoppingCart(){
        assertThat(shoppingCart.getProducts()).hasSize(1);
    }

    @Test
    void removeProductFromShoppingCart() {
        assertThat(shoppingCart.getProducts()).hasSize(1);

        shoppingCart.removeProduct(product);
        assertThat(shoppingCart.getProducts()).isEmpty();
    }

    @Test
    void calculateTotalPriceCorrectly() {
        assertThat(shoppingCart.getTotalPrice()).isEqualTo(BigDecimal.valueOf(10));
    }

    @Test
    void discountShouldLowerProductPrice() {
        shoppingCart.applyDiscountToProduct(product, 25);

        assertThat(product.getPrice()).isEqualTo(BigDecimal.valueOf(7.5));
    }

    @Test
    void discountShouldLowerShoppingCartsTotalPrice() {
        Product product2 = new Product(PRODUCT_PRICE);
        shoppingCart.addProduct(product2);

        shoppingCart.applyDiscountToCart(33);
        assertThat(shoppingCart.getTotalPrice()).isEqualTo(BigDecimal.valueOf(13.4));
    }
}
