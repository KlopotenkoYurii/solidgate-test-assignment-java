package com.klopotenko.solidgate.ui.page;

public final class PaymentCheckoutException extends RuntimeException {

    public PaymentCheckoutException(String message) {
        super(message);
    }

    public PaymentCheckoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
