package com.example.shop;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ShoppingCartTest {

    ShoppingCart shoppingCart;

    Product product;

    private static final BigDecimal PRODUCT_PRICE = new BigDecimal(10);

    @Test
    void addProductToShoppingCart(){
        shoppingCart = new ShoppingCart();
        product = new Product(PRODUCT_PRICE);

        shoppingCart.addProduct(product);

        assertThat(shoppingCart.getProducts()).hasSize(1);
    }

    @Test
    void removeProductFromShoppingCart() {
        shoppingCart = new ShoppingCart();
        product = new Product(PRODUCT_PRICE);

        shoppingCart.addProduct(product);
        assertThat(shoppingCart.getProducts()).hasSize(1);

        shoppingCart.removeProduct(product);
        assertThat(shoppingCart.getProducts()).isEmpty();
    }

    @Test
    void calculateTotalPriceCorrectly() {
        shoppingCart = new ShoppingCart();
        product = new Product(PRODUCT_PRICE);

        shoppingCart.addProduct(product);
        assertThat(shoppingCart.getTotalPrice()).isEqualTo(BigDecimal.valueOf(10));
    }

    @Test
    void discountShouldLowerProductPrice() {
        shoppingCart = new ShoppingCart();
        product = new Product(PRODUCT_PRICE);

        shoppingCart.applyDiscountToProduct(product, 25);

        assertThat(product.getPrice()).isEqualTo(BigDecimal.valueOf(7.50));
    }

    @Test
    void discountShouldLowerShoppingCartsTotalPrice() {
        shoppingCart = new ShoppingCart();
        product = new Product(PRODUCT_PRICE);
        Product product2 = new Product(PRODUCT_PRICE);

        shoppingCart.addProduct(product);
        shoppingCart.addProduct(product2);

        shoppingCart.applyDiscountToCart(33);
        assertThat(shoppingCart.getTotalPrice()).isEqualTo(BigDecimal.valueOf(13.40));
    }
}
