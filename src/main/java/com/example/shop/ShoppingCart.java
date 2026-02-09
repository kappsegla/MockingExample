package com.example.shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    List<Product> products = new ArrayList<>();

    BigDecimal productDiscount = BigDecimal.ZERO;
    double cartDiscountPercentage = 0;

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
        BigDecimal totalPrice = BigDecimal.ZERO;
        for(Product p : products)
            totalPrice = totalPrice.add(p.price);

        totalPrice = calculateDiscount(totalPrice, cartDiscountPercentage).subtract(productDiscount);

        return totalPrice.setScale(2, RoundingMode.HALF_UP);
    }

    public void applyDiscountToProduct(Product product, double discountPercentage) {
        BigDecimal originalPrice = product.price;
        productDiscount = calculateDiscount(originalPrice, discountPercentage);
    }


    public void applyDiscountToCart(double discountPercentage) {
        this.cartDiscountPercentage = discountPercentage;
    }

    public BigDecimal calculateDiscount(BigDecimal originalPrice, double discountPercentage){
        return originalPrice.multiply(BigDecimal.valueOf(1 - discountPercentage / 100));
    }
}
