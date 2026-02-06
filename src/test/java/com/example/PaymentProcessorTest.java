package com.example;

import com.example.payment.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentProcessor")
class PaymentProcessorTest {

    @Mock
    PaymentGateway paymentGateway;
    @Mock
    PaymentRepository paymentRepository;
    @Mock
    PaymentEmailSender emailSender;

    @Mock
    PaymentChargeResponse chargeResponse;

    private PaymentProcessor sut() {
        return new PaymentProcessor(
                paymentGateway,
                paymentRepository,
                emailSender,
                "sk_test_123456",
                "user@example.com"
        );
    }

    @Test
    @DisplayName("Givet amount <= 0 – när processPayment anropas – så kastas IllegalArgumentException")
    void throwsIfAmountIsNotPositive() {
        assertThatThrownBy(() -> sut().processPayment(0.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("amount");

        assertThatThrownBy(() -> sut().processPayment(-1.0))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(paymentGateway, paymentRepository, emailSender);
    }

    @Test
    @DisplayName("Givet lyckad charge – när processPayment anropas – så sparas betalning och mail skickas och true returneras")
    void successPath_savesAndEmails_andReturnsTrue() {
        when(paymentGateway.charge(eq("sk_test_123456"), eq(199.0))).thenReturn(chargeResponse);
        when(chargeResponse.isSuccess()).thenReturn(true);

        boolean result = sut().processPayment(199.0);

        assertThat(result).isTrue();
        verify(paymentRepository).saveSuccessfulPayment(199.0);
        verify(emailSender).sendPaymentConfirmation("user@example.com", 199.0);
    }

    @Test
    @DisplayName("Givet misslyckad charge – när processPayment anropas – så sparas inget och inget mail skickas och false returneras")
    void failurePath_doesNotSaveOrEmail_andReturnsFalse() {
        when(paymentGateway.charge(eq("sk_test_123456"), eq(199.0))).thenReturn(chargeResponse);
        when(chargeResponse.isSuccess()).thenReturn(false);

        boolean result = sut().processPayment(199.0);

        assertThat(result).isFalse();
        verify(paymentRepository, never()).saveSuccessfulPayment(anyDouble());
        verifyNoInteractions(emailSender);
    }
}
