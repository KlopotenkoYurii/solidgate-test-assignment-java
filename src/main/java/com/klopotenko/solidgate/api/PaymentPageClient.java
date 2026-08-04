package com.klopotenko.solidgate.api;

import com.klopotenko.solidgate.api.model.PaymentPageInitRequest;
import com.klopotenko.solidgate.api.model.PaymentPageInitResponse;
import com.klopotenko.solidgate.config.SolidgateCredentials;
import com.klopotenko.solidgate.json.SolidgateJsonMapper;
import com.klopotenko.solidgate.security.SolidgateSignatureGenerator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.net.URI;
import java.util.Objects;

public final class PaymentPageClient {

    private static final URI PRODUCTION_BASE_URI = URI.create("https://payment-page.solidgate.com");
    private static final String CREATE_PAYMENT_PAGE_PATH = "/api/v1/init";

    private final URI baseUri;
    private final SolidgateCredentials credentials;
    private final SolidgateJsonMapper jsonMapper;
    private final SolidgateSignatureGenerator signatureGenerator;

    public PaymentPageClient(SolidgateCredentials credentials) {
        this(PRODUCTION_BASE_URI, credentials);
    }

    public PaymentPageClient(URI baseUri, SolidgateCredentials credentials) {
        this.baseUri = Objects.requireNonNull(baseUri, "baseUri must not be null");
        this.credentials = Objects.requireNonNull(credentials, "credentials must not be null");
        this.jsonMapper = new SolidgateJsonMapper();
        this.signatureGenerator = new SolidgateSignatureGenerator(credentials);
    }

    public PaymentPageInitResponse createPaymentPage(PaymentPageInitRequest request) {
        Objects.requireNonNull(request, "request must not be null");

        var exactJsonBody = jsonMapper.write(request);
        var response = RestAssured.given()
                .baseUri(baseUri.toString())
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header("merchant", credentials.merchant())
                .header("signature", signatureGenerator.generate(exactJsonBody))
                .body(exactJsonBody)
                .when()
                .post(CREATE_PAYMENT_PAGE_PATH);

        var responseBody = response.asString();
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new SolidgateApiException(response.statusCode(), responseBody);
        }

        return jsonMapper.read(responseBody, PaymentPageInitResponse.class);
    }
}
