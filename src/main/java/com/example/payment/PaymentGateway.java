package com.example.payment;

public interface PaymentGateway {
    PaymentChargeResponse charge(String apiKey, double amount);
}
