package com.example.payment;

public interface PaymentEmailSender {
    void sendPaymentConfirmation(String toEmail, double amount);
}
