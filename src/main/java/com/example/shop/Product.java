package com.example.shop;

import java.math.BigDecimal;

public class Product {
    String name;
    BigDecimal price;

    public Product(String name, BigDecimal price){
        this.name = name;
        this.price = price;
    }
}
