package com.klopotenko.solidgate.api;

public final class PaymentPageCreationException extends RuntimeException {

    private final String errorCode;

    public PaymentPageCreationException(String errorCode, String details) {
        super("Solidgate rejected payment page request with code %s: %s"
                .formatted(errorCode, details));
        this.errorCode = errorCode;
    }

    public String errorCode() {
        return errorCode;
    }
}
