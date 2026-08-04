package com.klopotenko.solidgate.security;

import com.klopotenko.solidgate.config.SolidgateCredentials;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class SolidgateSignatureGenerator {

    private static final String HMAC_SHA_512 = "HmacSHA512";

    private final SolidgateCredentials credentials;

    public SolidgateSignatureGenerator(SolidgateCredentials credentials) {
        this.credentials = Objects.requireNonNull(credentials, "credentials must not be null");
    }

    public String generate(String exactJsonBody) {
        Objects.requireNonNull(exactJsonBody, "exactJsonBody must not be null");

        var signatureSource = credentials.merchant() + exactJsonBody + credentials.merchant();
        var digest = hmac(signatureSource);
        var lowercaseHex = HexFormat.of().formatHex(digest);

        return Base64.getEncoder().encodeToString(lowercaseHex.getBytes(StandardCharsets.UTF_8));
    }

    private byte[] hmac(String signatureSource) {
        try {
            var mac = Mac.getInstance(HMAC_SHA_512);
            var secret = new SecretKeySpec(
                    credentials.secretKey().getBytes(StandardCharsets.UTF_8), HMAC_SHA_512);
            mac.init(secret);
            return mac.doFinal(signatureSource.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to generate Solidgate request signature", exception);
        }
    }
}
