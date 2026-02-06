package com.example.shop;

import java.math.BigDecimal;

public class Product {
    BigDecimal price;

    public Product(BigDecimal price){
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
