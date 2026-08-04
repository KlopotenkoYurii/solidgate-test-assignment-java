package com.klopotenko.solidgate.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record OrderStatusResponse(
        Order order,
        Transaction transaction,
        Map<String, Transaction> transactions) {

    public OrderStatusResponse {
        transactions = transactions == null ? Map.of() : Map.copyOf(transactions);
    }

    public record Order(
            @JsonProperty("order_id") String orderId,
            long amount,
            String currency,
            String status) {}

    public record Transaction(
            String id,
            long amount,
            String currency,
            String operation,
            String status) {}
}
