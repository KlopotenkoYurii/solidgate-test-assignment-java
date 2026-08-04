package com.klopotenko.solidgate.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.klopotenko.solidgate.config.SolidgateCredentials;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderStatusClientTest {

    private static final String EXPECTED_SIGNATURE =
            "OWU2NmJmMzQyOWVjNjYyNjRjYTBlNGY3YzMwNjllNmZlNjMxMjZmOTFjNzZjYjYxNzU1NDhmNjVjZWFmODQ2NjhlYmMyMGFiNzk2NjZhZWVjMzk5YWJkOWNiZjVlYTI2MzJiNGVjZjUyZWUyMGJiYzJjOTY5YzRkYjQyNGY0MzI=";

    private MockWebServer server;
    private OrderStatusClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new OrderStatusClient(
                server.url("/").uri(), new SolidgateCredentials("public-key", "secret-key"));
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    @Test
    void sendsSignedStatusRequestAndMapsOrderDetails() throws InterruptedException {
        server.enqueue(new MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body("""
                        {
                          "order": {
                            "order_id": "order-123",
                            "amount": 1020,
                            "currency": "USD",
                            "status": "settle_ok"
                          }
                        }
                        """)
                .build());

        var response = client.getOrderStatus("order-123");
        var recordedRequest = server.takeRequest(1, TimeUnit.SECONDS);

        assertThat(recordedRequest).isNotNull();
        assertThat(recordedRequest.getMethod()).isEqualTo("POST");
        assertThat(recordedRequest.getTarget()).isEqualTo("/api/v1/status");
        assertThat(recordedRequest.getHeaders().get("Content-Type")).startsWith("application/json");
        assertThat(recordedRequest.getHeaders().get("merchant")).isEqualTo("public-key");
        assertThat(recordedRequest.getHeaders().get("signature")).isEqualTo(EXPECTED_SIGNATURE);
        assertThat(recordedRequest.getBody().utf8()).isEqualTo("{\"order_id\":\"order-123\"}");
        assertThat(response.order().orderId()).isEqualTo("order-123");
        assertThat(response.order().amount()).isEqualTo(1020);
        assertThat(response.order().currency()).isEqualTo("USD");
        assertThat(response.order().status()).isEqualTo("settle_ok");
    }

    @Test
    void rejectsBlankOrderIdBeforeSendingRequest() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> client.getOrderStatus("  "))
                .withMessageContaining("orderId");

        assertThat(server.getRequestCount()).isZero();
    }
}
