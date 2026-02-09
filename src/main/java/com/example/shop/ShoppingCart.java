package com.example.shop;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final PriceCalculator priceCalculator;
    Map<Product, Integer> products = new HashMap<>();
    private double cartDiscountPercentage = 0;

    BigDecimal productDiscount = BigDecimal.ZERO;

    public ShoppingCart(PriceCalculator priceCalculator){
        this.priceCalculator = priceCalculator;
    }

    public void addProduct(Product product) {
        products.merge(product, 1, Integer::sum);
    }

    public void removeProduct(Product product){
        products.remove(product);
    }

    public Map<Product, Integer> getProducts() {
        return products;
    }

    public BigDecimal getTotalPrice(){
        return priceCalculator.getTotalPrice(products, cartDiscountPercentage);
    }

    public void applyDiscountToCart(double discountPercentage) {
        this.cartDiscountPercentage = discountPercentage;
    }

    public void addSeveralProducts(Product product, int quantity) {

    }
}
