package com.example.shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    List<Product> products = new ArrayList<>();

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
        BigDecimal sum = BigDecimal.ZERO;
        for(Product p : products)
            sum = sum.add(p.price);

        return sum.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    public void applyDiscountToProduct(Product product, double discountPercentage) {
        BigDecimal originalPrice = product.price;
        BigDecimal discountPrice = originalPrice
                .multiply(BigDecimal.valueOf(1 - discountPercentage / 100));

        product.setPrice(discountPrice);
    }


    public void applyDiscountToCart(double discountPercentage) {
        for(Product p : products)
            applyDiscountToProduct(p, discountPercentage);
    }
}
