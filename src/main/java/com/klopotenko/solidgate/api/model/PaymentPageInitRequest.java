package com.klopotenko.solidgate.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentPageInitRequest(
        Order order,
        @JsonProperty("page_customization") PageCustomization pageCustomization) {

    public record Order(
            @JsonProperty("order_id") String orderId,
            long amount,
            String currency,
            @JsonProperty("order_description") String orderDescription,
            String type,
            @JsonProperty("settle_interval") int settleInterval,
            boolean force3ds,
            @JsonProperty("customer_email") String customerEmail,
            String language) {}

    public record PageCustomization(@JsonProperty("public_name") String publicName) {}
}
