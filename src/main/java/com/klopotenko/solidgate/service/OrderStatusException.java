package com.klopotenko.solidgate.service;

public final class OrderStatusException extends RuntimeException {

    public OrderStatusException(String message) {
        super(message);
    }

    public OrderStatusException(String message, Throwable cause) {
        super(message, cause);
    }
}
