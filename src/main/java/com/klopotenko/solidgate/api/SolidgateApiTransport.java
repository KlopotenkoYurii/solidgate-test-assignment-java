package com.klopotenko.solidgate.api;

import com.klopotenko.solidgate.config.SolidgateCredentials;
import com.klopotenko.solidgate.json.SolidgateJsonMapper;
import com.klopotenko.solidgate.security.SolidgateSignatureGenerator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.net.URI;
import java.util.Objects;

final class SolidgateApiTransport {

    private final SolidgateCredentials credentials;
    private final SolidgateJsonMapper jsonMapper;
    private final SolidgateSignatureGenerator signatureGenerator;

    SolidgateApiTransport(SolidgateCredentials credentials) {
        this.credentials = Objects.requireNonNull(credentials, "credentials must not be null");
        this.jsonMapper = new SolidgateJsonMapper();
        this.signatureGenerator = new SolidgateSignatureGenerator(credentials);
    }

    <T> T post(URI baseUri, String path, Object request, Class<T> responseType) {
        var exactJsonBody = jsonMapper.write(request);
        var response = RestAssured.given()
                .baseUri(baseUri.toString())
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header("merchant", credentials.merchant())
                .header("signature", signatureGenerator.generate(exactJsonBody))
                .body(exactJsonBody)
                .when()
                .post(path);

        var responseBody = response.asString();
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new SolidgateApiException(response.statusCode(), responseBody);
        }

        return jsonMapper.read(responseBody, responseType);
    }
}
