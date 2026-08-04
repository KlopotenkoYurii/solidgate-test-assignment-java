package com.klopotenko.solidgate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.klopotenko.solidgate.api.PaymentPageCreationException;
import com.klopotenko.solidgate.api.model.OrderStatusResponse;
import com.klopotenko.solidgate.api.model.PaymentPageInitRequest;
import com.klopotenko.solidgate.api.model.PaymentPageInitResponse;
import com.klopotenko.solidgate.ui.model.CardDetails;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class SuccessfulPaymentFlowTest {

    @Test
    void createsPageCompletesUiPaymentAndReturnsSettledOrder() {
        var request = request("order-123");
        var card = new CardDetails("4067429974719265", "12/30", "123", "Test User", "test@solidgate.com");
        var createdRequest = new AtomicReference<PaymentPageInitRequest>();
        var openedPageUrl = new AtomicReference<String>();
        var submittedCard = new AtomicReference<CardDetails>();
        var requestedOrderIds = new ArrayList<String>();
        var settledOrder = settledOrder("order-123");
        var flow = new SuccessfulPaymentFlow(
                paymentPageRequest -> {
                    createdRequest.set(paymentPageRequest);
                    return new PaymentPageInitResponse("https://pay.example/order-123", "page-456");
                },
                (pageUrl, cardDetails) -> {
                    openedPageUrl.set(pageUrl);
                    submittedCard.set(cardDetails);
                },
                orderId -> {
                    requestedOrderIds.add(orderId);
                    return settledOrder;
                },
                new OrderStatusAwaiter(Duration.ofSeconds(1), Duration.ofMillis(1)));

        var result = flow.execute(request, card);

        assertThat(result).isSameAs(settledOrder);
        assertThat(createdRequest).hasValue(request);
        assertThat(openedPageUrl).hasValue("https://pay.example/order-123");
        assertThat(submittedCard).hasValue(card);
        assertThat(requestedOrderIds).isEqualTo(List.of("order-123"));
    }

    @Test
    void explainsPaymentPageCreationFailureWithStepAndAction() {
        var flow = new SuccessfulPaymentFlow(
                request -> {
                    throw new PaymentPageCreationException("1.01", "[\"Authentication failed\"]");
                },
                (pageUrl, card) -> {},
                orderId -> settledOrder(orderId),
                new OrderStatusAwaiter(Duration.ofSeconds(1), Duration.ofMillis(1)));

        assertThatThrownBy(() -> flow.execute(request("order-123"), testCard()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("[CREATE_PAYMENT_PAGE] FAILED")
                .hasMessageContaining("verify SOLIDGATE_PUBLIC_KEY and SOLIDGATE_SECRET_KEY");
    }

    private static PaymentPageInitRequest request(String orderId) {
        return new PaymentPageInitRequest(
                new PaymentPageInitRequest.Order(
                        orderId, 1020, "USD", "Premium package", "auth", 0, false,
                        "test@solidgate.com", "en"),
                new PaymentPageInitRequest.PageCustomization("Solidgate Test Store"));
    }

    private static CardDetails testCard() {
        return new CardDetails("4067429974719265", "12/30", "123", "Test User", "test@solidgate.com");
    }

    private static OrderStatusResponse settledOrder(String orderId) {
        var order = new OrderStatusResponse.Order(orderId, 1020, "USD", "settle_ok");
        var transaction = new OrderStatusResponse.Transaction(
                "transaction-456", 1020, "USD", "settle", "success");
        return new OrderStatusResponse(order, transaction, Map.of(transaction.id(), transaction));
    }
}
