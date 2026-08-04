package com.klopotenko.solidgate.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentPageInitRequest(
        @JsonProperty("order_id") String orderId,
        long amount,
        String currency,
        @JsonProperty("order_description") String orderDescription,
        @JsonProperty("customer_email") String customerEmail,
        @JsonProperty("ip_address") String ipAddress,
        String platform) {}
