package com.klopotenko.solidgate.api.model;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public final class PaymentPageRequestBuilder {

    private static final String PAYMENT_TYPE = "auth";
    private static final int IMMEDIATE_SETTLEMENT = 0;
    private static final String DEFAULT_LANGUAGE = "en";

    private final Supplier<String> orderIdSupplier;
    private long amount;
    private String currency;
    private String description;
    private String customerEmail;
    private String publicName;

    public PaymentPageRequestBuilder() {
        this(() -> UUID.randomUUID().toString());
    }

    PaymentPageRequestBuilder(Supplier<String> orderIdSupplier) {
        this.orderIdSupplier = Objects.requireNonNull(orderIdSupplier, "orderIdSupplier must not be null");
    }

    public PaymentPageRequestBuilder amount(long amount) {
        this.amount = amount;
        return this;
    }

    public PaymentPageRequestBuilder currency(String currency) {
        this.currency = currency;
        return this;
    }

    public PaymentPageRequestBuilder description(String description) {
        this.description = description;
        return this;
    }

    public PaymentPageRequestBuilder customerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
        return this;
    }

    public PaymentPageRequestBuilder publicName(String publicName) {
        this.publicName = publicName;
        return this;
    }

    public PaymentPageInitRequest build() {
        var order = new PaymentPageInitRequest.Order(
                required(orderIdSupplier.get(), "generated orderId"),
                amount,
                required(currency, "currency"),
                required(description, "description"),
                PAYMENT_TYPE,
                IMMEDIATE_SETTLEMENT,
                false,
                required(customerEmail, "customerEmail"),
                DEFAULT_LANGUAGE);
        var customization = new PaymentPageInitRequest.PageCustomization(
                required(publicName, "publicName"));

        return new PaymentPageInitRequest(order, customization);
    }

    private static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(fieldName + " must not be blank");
        }
        return value;
    }
}
