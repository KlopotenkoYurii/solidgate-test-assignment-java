package com.klopotenko.solidgate.api;

import com.klopotenko.solidgate.api.model.PaymentPageInitRequest;
import com.klopotenko.solidgate.api.model.PaymentPageInitResponse;
import com.klopotenko.solidgate.config.SolidgateCredentials;
import java.net.URI;
import java.util.Objects;

public final class PaymentPageClient {

    private static final URI PRODUCTION_BASE_URI = URI.create("https://payment-page.solidgate.com");
    private static final String CREATE_PAYMENT_PAGE_PATH = "/api/v1/init";

    private final URI baseUri;
    private final SolidgateApiTransport transport;

    public PaymentPageClient(SolidgateCredentials credentials) {
        this(PRODUCTION_BASE_URI, credentials);
    }

    public PaymentPageClient(URI baseUri, SolidgateCredentials credentials) {
        this.baseUri = Objects.requireNonNull(baseUri, "baseUri must not be null");
        this.transport = new SolidgateApiTransport(credentials);
    }

    public PaymentPageInitResponse createPaymentPage(PaymentPageInitRequest request) {
        Objects.requireNonNull(request, "request must not be null");

        var paymentPage = transport.post(
                baseUri, CREATE_PAYMENT_PAGE_PATH, request, PaymentPageInitResponse.class);
        if (paymentPage.url() == null || paymentPage.url().isBlank()) {
            var errorCode = paymentPage.error() == null ? "unknown" : paymentPage.error().code();
            var details = errorDetails(paymentPage.error());
            throw new PaymentPageCreationException(errorCode, details);
        }
        return paymentPage;
    }

    private static String errorDetails(PaymentPageInitResponse.Error error) {
        if (error == null) {
            return "missing payment page URL";
        }
        if (error.message() != null) {
            return error.message().toString();
        }
        if (error.messages() != null) {
            return error.messages().toString();
        }
        return "missing payment page URL";
    }
}
