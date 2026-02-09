package com.example.shop;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {

    private final PriceCalculator priceCalculator;
    Map<Product, Integer> products = new HashMap<>();
    private double cartDiscountPercentage = 0;

    public ShoppingCart(PriceCalculator priceCalculator){
        this.priceCalculator = priceCalculator;
    }

    public void addProducts(Product product, Integer quantity) {
        products.merge(product, quantity, Integer::sum);
    }

    public void removeProduct(Product product, Integer quantity){
        int oldQuantity = products.get(product);
        int newQuantity = oldQuantity - quantity;

        if(newQuantity <= 0)
            products.remove(product);
        else
            products.put(product, newQuantity);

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
}
