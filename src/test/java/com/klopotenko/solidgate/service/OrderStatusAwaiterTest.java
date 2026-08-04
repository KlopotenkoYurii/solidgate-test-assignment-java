package com.klopotenko.solidgate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.klopotenko.solidgate.api.model.OrderStatusResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OrderStatusAwaiterTest {

    private final OrderStatusAwaiter awaiter =
            new OrderStatusAwaiter(Duration.ofSeconds(1), Duration.ofMillis(1));

    @Test
    void pollsIntermediateStatusesUntilOrderIsSettled() {
        var responses = List.of(
                response("processing", "processing"),
                response("auth_ok", "success"),
                response("settle_ok", "success"));
        var requestCount = new AtomicInteger();

        var result = awaiter.awaitSuccessfulOrder(() ->
                responses.get(Math.min(requestCount.getAndIncrement(), responses.size() - 1)));

        assertThat(result.order().status()).isEqualTo("settle_ok");
        assertThat(result.transaction().status()).isEqualTo("success");
        assertThat(requestCount).hasValue(3);
    }

    @Test
    void acceptsSettledOrderWhenSuccessfulTransactionIsProvidedInTransactionsMap() {
        var order = new OrderStatusResponse.Order("order-123", 1020, "USD", "settle_ok");
        var transaction = new OrderStatusResponse.Transaction(
                "transaction-456", 1020, "USD", "settle", "success");
        var response = new OrderStatusResponse(
                order, null, Map.of(transaction.id(), transaction));

        var result = awaiter.awaitSuccessfulOrder(() -> response);

        assertThat(result).isSameAs(response);
    }

    @Test
    void stopsImmediatelyWhenAuthorizationFails() {
        var requestCount = new AtomicInteger();

        assertThatThrownBy(() -> awaiter.awaitSuccessfulOrder(() -> {
                    requestCount.incrementAndGet();
                    return response("auth_failed", "fail");
                }))
                .isInstanceOf(OrderStatusException.class)
                .hasMessageContaining("auth_failed")
                .hasMessageContaining("order-123");

        assertThat(requestCount).hasValue(1);
    }

    @Test
    void stopsImmediatelyWhenTransactionFails() {
        var requestCount = new AtomicInteger();

        assertThatThrownBy(() -> awaiter.awaitSuccessfulOrder(() -> {
                    requestCount.incrementAndGet();
                    return response("processing", "fail");
                }))
                .isInstanceOf(OrderStatusException.class)
                .hasMessageContaining("transaction-456")
                .hasMessageContaining("fail");

        assertThat(requestCount).hasValue(1);
    }

    @Test
    void stopsImmediatelyWhenTransactionFromMapFails() {
        var order = new OrderStatusResponse.Order("order-123", 1020, "USD", "processing");
        var transaction = new OrderStatusResponse.Transaction(
                "transaction-456", 1020, "USD", "auth", "fail");
        var response = new OrderStatusResponse(
                order, null, Map.of(transaction.id(), transaction));
        var requestCount = new AtomicInteger();

        assertThatThrownBy(() -> awaiter.awaitSuccessfulOrder(() -> {
                    requestCount.incrementAndGet();
                    return response;
                }))
                .isInstanceOf(OrderStatusException.class)
                .hasMessageContaining("transaction-456")
                .hasMessageContaining("fail");

        assertThat(requestCount).hasValue(1);
    }

    @Test
    void reportsLastKnownStateWhenPollingTimesOut() {
        var shortAwaiter =
                new OrderStatusAwaiter(Duration.ofMillis(50), Duration.ofMillis(5));

        assertThatThrownBy(() ->
                        shortAwaiter.awaitSuccessfulOrder(() -> response("auth_ok", "success")))
                .isInstanceOf(OrderStatusException.class)
                .hasMessageContaining("order-123")
                .hasMessageContaining("auth_ok")
                .hasMessageContaining("50 ms");
    }

    @ParameterizedTest
    @ValueSource(strings = {"void_ok", "partial_settled", "refunded"})
    void stopsOnTerminalNonSuccessfulOrderStatus(String terminalStatus) {
        var shortAwaiter =
                new OrderStatusAwaiter(Duration.ofMillis(50), Duration.ofMillis(5));

        assertThatThrownBy(() ->
                        shortAwaiter.awaitSuccessfulOrder(() -> response(terminalStatus, "success")))
                .isInstanceOf(OrderStatusException.class)
                .hasMessageContaining("terminal status")
                .hasMessageContaining(terminalStatus);
    }

    private static OrderStatusResponse response(String orderStatus, String transactionStatus) {
        var order = new OrderStatusResponse.Order("order-123", 1020, "USD", orderStatus);
        var transaction = new OrderStatusResponse.Transaction(
                "transaction-456", 1020, "USD", "settle", transactionStatus);
        return new OrderStatusResponse(order, transaction, Map.of(transaction.id(), transaction));
    }
}
