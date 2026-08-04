package com.klopotenko.solidgate.api;

import com.klopotenko.solidgate.api.model.OrderStatusRequest;
import com.klopotenko.solidgate.api.model.OrderStatusResponse;
import com.klopotenko.solidgate.config.SolidgateCredentials;
import java.net.URI;
import java.util.Objects;

public final class OrderStatusClient {

    private static final URI PRODUCTION_BASE_URI = URI.create("https://pay.solidgate.com");
    private static final String ORDER_STATUS_PATH = "/api/v1/status";

    private final URI baseUri;
    private final SolidgateApiTransport transport;

    public OrderStatusClient(SolidgateCredentials credentials) {
        this(PRODUCTION_BASE_URI, credentials);
    }

    public OrderStatusClient(URI baseUri, SolidgateCredentials credentials) {
        this.baseUri = Objects.requireNonNull(baseUri, "baseUri must not be null");
        this.transport = new SolidgateApiTransport(credentials);
    }

    public OrderStatusResponse getOrderStatus(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }

        return transport.post(
                baseUri,
                ORDER_STATUS_PATH,
                new OrderStatusRequest(orderId),
                OrderStatusResponse.class);
    }
}
