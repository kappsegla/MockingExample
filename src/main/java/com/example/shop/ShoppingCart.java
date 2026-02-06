package com.example.shop;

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

    public double getTotalPrice(){
        double sum = 0;
        for(Product p : products)
            sum += p.price;

        return sum;
    }

    public void applyDiscountToProduct(Product product, double discountPercentage) {
        double discountPrice = product.price * (1 - discountPercentage / 100);
        product.setPrice(discountPrice);
    }


}
