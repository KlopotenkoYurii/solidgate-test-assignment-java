package com.klopotenko.solidgate.api.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PaymentPageRequestBuilderTest {

    @Test
    void buildsImmediatelySettledNon3dsOrderWithGeneratedId() {
        var request = new PaymentPageRequestBuilder(() -> "order-123")
                .amount(1020)
                .currency("USD")
                .description("Premium package")
                .customerEmail("test@solidgate.com")
                .publicName("Solidgate Test Store")
                .build();

        assertThat(request.order())
                .isEqualTo(new PaymentPageInitRequest.Order(
                        "order-123",
                        1020,
                        "USD",
                        "Premium package",
                        "auth",
                        0,
                        false,
                        "test@solidgate.com",
                        "en"));
        assertThat(request.pageCustomization())
                .isEqualTo(new PaymentPageInitRequest.PageCustomization("Solidgate Test Store"));
    }

    @Test
    void generatesDifferentOrderIdForEveryBuild() {
        var builder = new PaymentPageRequestBuilder()
                .amount(1020)
                .currency("USD")
                .description("Premium package")
                .customerEmail("test@solidgate.com")
                .publicName("Solidgate Test Store");

        var firstRequest = builder.build();
        var secondRequest = builder.build();

        assertThat(firstRequest.order().orderId()).isNotBlank();
        assertThat(secondRequest.order().orderId()).isNotBlank();
        assertThat(firstRequest.order().orderId()).isNotEqualTo(secondRequest.order().orderId());
    }
}
