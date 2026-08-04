package com.klopotenko.solidgate.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.klopotenko.solidgate.api.model.PaymentPageInitRequest;
import com.klopotenko.solidgate.config.SolidgateCredentials;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentPageClientTest {

    private static final String EXACT_REQUEST_BODY = """
            {"order":{"order_id":"order-123","amount":1020,"currency":"USD","order_description":"Premium package","type":"auth","settle_interval":0,"force3ds":false,"customer_email":"test@solidgate.com","language":"en"},"page_customization":{"public_name":"Solidgate Test Store"}}""";
    private static final String EXPECTED_SIGNATURE =
            "Y2VkN2RkNTdmMWNlMThiOWE5MzZhNWJjNGMxMTkyNzNmM2MyMjE1MzE2NjQ3MzMyMmUwMDM2ZmE4YzgwN2JmNGFiM2VmNTJmYWVkN2UyMWUwOWEwOWE2OTc5MGRlZGNmNWZlNGRiMTdhMTYzMmM3YjRiYTFmMzU0YjVmOGE0ZDU=";

    private MockWebServer server;
    private PaymentPageClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new PaymentPageClient(
                server.url("/").uri(), new SolidgateCredentials("public-key", "secret-key"));
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    @Test
    void sendsSignedCreatePageRequestAndMapsSuccessfulResponse() throws InterruptedException {
        server.enqueue(new MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body("""
                        {
                          "url": "https://pay.example/order-123",
                          "id": "page-456"
                        }
                        """)
                .build());

        var response = client.createPaymentPage(paymentPageRequest());
        var recordedRequest = server.takeRequest(1, TimeUnit.SECONDS);

        assertThat(recordedRequest).isNotNull();
        assertThat(recordedRequest.getMethod()).isEqualTo("POST");
        assertThat(recordedRequest.getTarget()).isEqualTo("/api/v1/init");
        assertThat(recordedRequest.getHeaders().get("Content-Type")).startsWith("application/json");
        assertThat(recordedRequest.getHeaders().get("merchant")).isEqualTo("public-key");
        assertThat(recordedRequest.getHeaders().get("signature")).isEqualTo(EXPECTED_SIGNATURE);
        assertThat(recordedRequest.getBody().utf8()).isEqualTo(EXACT_REQUEST_BODY);
        assertThat(response.url()).isEqualTo("https://pay.example/order-123");
        assertThat(response.id()).isEqualTo("page-456");
    }

    @Test
    void exposesHttpStatusAndResponseBodyWhenCreatePageRequestFails() {
        var responseBody = "{\"error\":{\"code\":\"invalid_data\",\"message\":\"Invalid amount\"}}";
        server.enqueue(new MockResponse.Builder()
                .code(422)
                .addHeader("Content-Type", "application/json")
                .body(responseBody)
                .build());

        var exception = catchThrowableOfType(
                SolidgateApiException.class,
                () -> client.createPaymentPage(paymentPageRequest()));

        assertThat(exception.statusCode()).isEqualTo(422);
        assertThat(exception.responseBody()).isEqualTo(responseBody);
        assertThat(exception.getMessage()).isEqualTo("Solidgate API request failed with HTTP 422");
    }

    @Test
    void exposesSolidgateErrorWhenSuccessfulHttpResponseHasNoPaymentPage() {
        server.enqueue(new MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body("""
                        {
                          "error": {
                            "code": "2.01",
                            "message": {
                              "order.type": "is required"
                            }
                          }
                        }
                        """)
                .build());

        var exception = catchThrowableOfType(
                PaymentPageCreationException.class,
                () -> client.createPaymentPage(paymentPageRequest()));

        assertThat(exception.errorCode()).isEqualTo("2.01");
        assertThat(exception.getMessage())
                .isEqualTo("Solidgate rejected payment page request with code 2.01: "
                        + "{\"order.type\":\"is required\"}");
    }

    @Test
    void exposesAuthenticationMessagesFromSolidgateErrorEnvelope() {
        server.enqueue(new MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body("""
                        {
                          "error": {
                            "code": "1.01",
                            "messages": ["Authentication failed"]
                          }
                        }
                        """)
                .build());

        var exception = catchThrowableOfType(
                PaymentPageCreationException.class,
                () -> client.createPaymentPage(paymentPageRequest()));

        assertThat(exception.errorCode()).isEqualTo("1.01");
        assertThat(exception.getMessage())
                .isEqualTo("Solidgate rejected payment page request with code 1.01: "
                        + "[\"Authentication failed\"]");
    }

    private PaymentPageInitRequest paymentPageRequest() {
        return new PaymentPageInitRequest(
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
    }
}
