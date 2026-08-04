package com.klopotenko.solidgate.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrderStatusRequest(@JsonProperty("order_id") String orderId) {}
