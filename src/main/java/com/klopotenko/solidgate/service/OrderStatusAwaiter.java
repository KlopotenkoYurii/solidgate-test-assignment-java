package com.klopotenko.solidgate.service;

import static org.awaitility.Awaitility.await;

import com.klopotenko.solidgate.api.model.OrderStatusResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.awaitility.core.ConditionTimeoutException;

public final class OrderStatusAwaiter {

    private static final Set<String> TERMINAL_UNSUCCESSFUL_ORDER_STATUSES =
            Set.of("auth_failed", "void_ok", "partial_settled", "refunded");

    private final Duration timeout;
    private final Duration pollInterval;

    public OrderStatusAwaiter(Duration timeout, Duration pollInterval) {
        this.timeout = Objects.requireNonNull(timeout, "timeout must not be null");
        this.pollInterval = Objects.requireNonNull(pollInterval, "pollInterval must not be null");
    }

    public OrderStatusResponse awaitSuccessfulOrder(Supplier<OrderStatusResponse> statusSupplier) {
        Objects.requireNonNull(statusSupplier, "statusSupplier must not be null");
        var latestResponse = new AtomicReference<OrderStatusResponse>();

        try {
            await("Solidgate order to reach settle_ok")
                    .pollDelay(Duration.ZERO)
                    .pollInterval(pollInterval)
                    .atMost(timeout)
                    .until(() -> {
                        var response = statusSupplier.get();
                        latestResponse.set(response);
                        failOnTerminalError(response);
                        return isSuccessful(response);
                    });
        } catch (ConditionTimeoutException exception) {
            throw timeoutException(latestResponse.get(), exception);
        }

        return latestResponse.get();
    }

    private OrderStatusException timeoutException(
            OrderStatusResponse response, ConditionTimeoutException cause) {
        var orderId = response != null && response.order() != null
                ? response.order().orderId()
                : "unknown";
        var orderStatus = response != null && response.order() != null
                ? response.order().status()
                : "unknown";
        return new OrderStatusException(
                "Timed out after %d ms waiting for order %s; last status was %s"
                        .formatted(timeout.toMillis(), orderId, orderStatus),
                cause);
    }

    private void failOnTerminalError(OrderStatusResponse response) {
        if (response != null
                && response.order() != null
                && TERMINAL_UNSUCCESSFUL_ORDER_STATUSES.contains(response.order().status())) {
            throw new OrderStatusException("Order %s reached terminal status %s"
                    .formatted(response.order().orderId(), response.order().status()));
        }
        var failedTransaction = transactions(response)
                .filter(transaction -> "fail".equals(transaction.status()))
                .findFirst();
        if (failedTransaction.isPresent()) {
            throw new OrderStatusException("Transaction %s reached terminal status fail"
                    .formatted(failedTransaction.orElseThrow().id()));
        }
    }

    private boolean isSuccessful(OrderStatusResponse response) {
        return response != null
                && response.order() != null
                && "settle_ok".equals(response.order().status())
                && transactions(response)
                        .anyMatch(transaction -> "success".equals(transaction.status()));
    }

    private Stream<OrderStatusResponse.Transaction> transactions(OrderStatusResponse response) {
        if (response == null) {
            return Stream.empty();
        }
        return Stream.concat(
                Stream.ofNullable(response.transaction()),
                response.transactions().values().stream());
    }
}
