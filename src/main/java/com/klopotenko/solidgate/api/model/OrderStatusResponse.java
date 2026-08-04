package com.klopotenko.solidgate.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrderStatusResponse(Order order) {

    public record Order(
            @JsonProperty("order_id") String orderId,
            long amount,
            String currency,
            String status) {}
}
