package com.klopotenko.solidgate.service;

public final class PaymentFlowException extends RuntimeException {

    public PaymentFlowException(PaymentFlowStep step, RuntimeException cause) {
        super("[" + step + "] FAILED" + System.lineSeparator()
                + "Reason: " + cause.getMessage() + System.lineSeparator()
                + "Action: " + step.action(), cause);
    }
}
