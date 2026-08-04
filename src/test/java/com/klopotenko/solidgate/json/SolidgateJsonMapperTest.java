package com.klopotenko.solidgate.json;

import static org.assertj.core.api.Assertions.assertThat;

import com.klopotenko.solidgate.api.model.OrderStatusRequest;
import com.klopotenko.solidgate.api.model.OrderStatusResponse;
import com.klopotenko.solidgate.api.model.PaymentPageInitRequest;
import com.klopotenko.solidgate.api.model.PaymentPageInitResponse;
import org.junit.jupiter.api.Test;

class SolidgateJsonMapperTest {

    private final SolidgateJsonMapper jsonMapper = new SolidgateJsonMapper();

    @Test
    void serializesPaymentPageRequestUsingApiFieldNamesAndOmitsAbsentOptionalFields() {
        var request = new PaymentPageInitRequest(
                new PaymentPageInitRequest.Order(
                        "order-123",
                        1020,
                        "USD",
                        "Premium package",
                        "auth",
                        0,
                        false,
                        "test@solidgate.com",
                        "en"),
                new PaymentPageInitRequest.PageCustomization("Solidgate Test Store"));

        var json = jsonMapper.write(request);

        assertThat(json).isEqualTo(
                "{\"order\":{\"order_id\":\"order-123\",\"amount\":1020,\"currency\":\"USD\","
                        + "\"order_description\":\"Premium package\",\"type\":\"auth\","
                        + "\"settle_interval\":0,\"force3ds\":false,"
                        + "\"customer_email\":\"test@solidgate.com\",\"language\":\"en\"},"
                        + "\"page_customization\":{\"public_name\":\"Solidgate Test Store\"}}");
    }

    @Test
    void serializesOrderStatusRequestUsingApiFieldName() {
        var json = jsonMapper.write(new OrderStatusRequest("order-123"));

        assertThat(json).isEqualTo("{\"order_id\":\"order-123\"}");
    }

    @Test
    void deserializesPaymentPageResponse() {
        var json = """
                {
                  "url": "https://pay.example/order-123",
                  "id": "page-456",
                  "provider_metadata": {"trace_id": "trace-789"}
                }
                """;

        var response = jsonMapper.read(json, PaymentPageInitResponse.class);

        assertThat(response.url()).isEqualTo("https://pay.example/order-123");
        assertThat(response.id()).isEqualTo("page-456");
    }

    @Test
    void deserializesOrderStatusResponse() {
        var json = """
                {
                  "order": {
                    "order_id": "order-123",
                    "amount": 1020,
                    "currency": "USD",
                    "status": "settle_ok"
                  },
                  "transaction": {
                    "id": "transaction-456",
                    "amount": 1020,
                    "currency": "USD",
                    "operation": "settle",
                    "status": "success"
                  },
                  "transactions": {
                    "transaction-456": {
                      "id": "transaction-456",
                      "amount": 1020,
                      "currency": "USD",
                      "operation": "settle",
                      "status": "success"
                    }
                  },
                  "extra": "ignored"
                }
                """;

        var response = jsonMapper.read(json, OrderStatusResponse.class);

        assertThat(response.order().orderId()).isEqualTo("order-123");
        assertThat(response.order().amount()).isEqualTo(1020);
        assertThat(response.order().currency()).isEqualTo("USD");
        assertThat(response.order().status()).isEqualTo("settle_ok");
        assertThat(response.transaction().id()).isEqualTo("transaction-456");
        assertThat(response.transaction().amount()).isEqualTo(1020);
        assertThat(response.transaction().currency()).isEqualTo("USD");
        assertThat(response.transaction().operation()).isEqualTo("settle");
        assertThat(response.transaction().status()).isEqualTo("success");
        assertThat(response.transactions()).containsOnlyKeys("transaction-456");
        assertThat(response.transactions().get("transaction-456").status()).isEqualTo("success");
    }
}
