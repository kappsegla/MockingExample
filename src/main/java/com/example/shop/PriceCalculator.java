package com.example.shop;

import java.math.BigDecimal;
import java.util.Map;

public interface PriceCalculator {
    BigDecimal getTotalPrice(Map<Product, Integer> products, double cartDiscountPercentage);
}
