package com.klopotenko.solidgate.service;

import java.io.PrintStream;
import java.util.Objects;
import java.util.function.Consumer;

public final class PaymentFlowReporter {

    private static final PaymentFlowReporter NO_OP = new PaymentFlowReporter(message -> {});

    private final Consumer<String> messageSink;

    public PaymentFlowReporter(Consumer<String> messageSink) {
        this.messageSink = Objects.requireNonNull(messageSink, "messageSink must not be null");
    }

    public static PaymentFlowReporter console(PrintStream output) {
        Objects.requireNonNull(output, "output must not be null");
        return new PaymentFlowReporter(output::println);
    }

    static PaymentFlowReporter noOp() {
        return NO_OP;
    }

    void started(PaymentFlowStep step) {
        messageSink.accept("[" + step + "] STARTED");
    }

    void completed(PaymentFlowStep step) {
        messageSink.accept("[" + step + "] COMPLETED");
    }

    void failed(PaymentFlowStep step, RuntimeException failure) {
        messageSink.accept("[" + step + "] FAILED" + System.lineSeparator()
                + "Reason: " + failure.getMessage() + System.lineSeparator()
                + "Action: " + step.action());
    }
}
