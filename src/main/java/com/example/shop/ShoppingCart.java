package com.example.shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    private final PriceCalculator priceCalculator;
    List<Product> products = new ArrayList<>();
    private double cartDiscountPercentage = 0;

    BigDecimal productDiscount = BigDecimal.ZERO;

    public ShoppingCart(PriceCalculator priceCalculator){
        this.priceCalculator = priceCalculator;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void removeProduct(Product product){
        products.remove(product);
    }

    public List<Product> getProducts() {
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
