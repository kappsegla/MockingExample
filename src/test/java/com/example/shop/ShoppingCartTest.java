package com.example.shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ShoppingCartTest {

    @Mock
    PriceCalculator priceCalculator;

    @InjectMocks
    ShoppingCart shoppingCart;

    Product product;

    private static final BigDecimal PRODUCT_PRICE = BigDecimal.valueOf(14);

    @BeforeEach
    void startup(){
        product = new Product("Avocado", PRODUCT_PRICE);
        shoppingCart.addProducts(product, 1);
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
    void removeAllProductsFromShoppingCart() {
        assertThat(shoppingCart.getProducts()).hasSize(1);

        shoppingCart.removeProduct(product, 1);
        assertThat(shoppingCart.getProducts()).isEmpty();
    }

    @Test
    void removeSomeProductsFromShoppingCart() {
        product = new Product("Avocado", PRODUCT_PRICE);
        shoppingCart.addProducts(product, 1);

        assertThat(shoppingCart.getProducts()).hasSize(2);

        shoppingCart.removeProduct(product, 1);
        assertThat(shoppingCart.getProducts()).hasSize(1);
    }

    /**
     * Since there is only one product in the shopping cart the expected value is
     * the product price (constant)
     */
    @Test
    void calculateTotalPriceCorrectly() {
        Mockito.when(priceCalculator.getTotalPrice(shoppingCart.getProducts(), 0))
                .thenReturn(PRODUCT_PRICE);

        assertThat(shoppingCart.getTotalPrice()).isEqualByComparingTo(PRODUCT_PRICE);
    }

    @Test
    void discountShouldLowerShoppingCartsTotalPrice() {
        double discountPercentage = 33;
        BigDecimal expectedValue = BigDecimal.valueOf(9.38);

        Mockito.when(priceCalculator.getTotalPrice(shoppingCart.getProducts(), discountPercentage))
                .thenReturn(expectedValue);

        shoppingCart.applyDiscountToCart(discountPercentage);
        assertThat(shoppingCart.getTotalPrice()).isEqualByComparingTo(expectedValue);
    }

    /**
     * Expected size 5 since one product is added to cart in BeforeEach
     */
    @Test
    void shouldBeAbleToSpecifyHowManyProductsToAdd() {
        BigDecimal price = BigDecimal.valueOf(4);
        Product banana = new Product("banana", price);

        shoppingCart.addProducts(banana, 4);

        assertThat(shoppingCart.products).hasSize(5);
    }
}
