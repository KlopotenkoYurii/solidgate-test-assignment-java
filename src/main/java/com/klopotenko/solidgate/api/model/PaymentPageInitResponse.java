package com.klopotenko.solidgate.api.model;

import com.fasterxml.jackson.databind.JsonNode;

public record PaymentPageInitResponse(String url, String id, Error error) {

    public PaymentPageInitResponse(String url, String id) {
        this(url, id, null);
    }

    public record Error(String code, JsonNode message, JsonNode messages) {}
}
