package com.klopotenko.solidgate.service;

enum PaymentFlowStep {
    CREATE_PAYMENT_PAGE("verify SOLIDGATE_PUBLIC_KEY and SOLIDGATE_SECRET_KEY"),
    COMPLETE_CHECKOUT("correct the highlighted payment fields and retry"),
    VERIFY_ORDER_STATUS("inspect the order status response and polling timeout");

    private final String action;

    PaymentFlowStep(String action) {
        this.action = action;
    }

    String action() {
        return action;
    }
}
