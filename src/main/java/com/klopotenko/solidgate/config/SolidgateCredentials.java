package com.klopotenko.solidgate.config;

import java.util.Map;
import java.util.Objects;

public final class SolidgateCredentials {

    public static final String PUBLIC_KEY_VARIABLE = "SOLIDGATE_PUBLIC_KEY";
    public static final String SECRET_KEY_VARIABLE = "SOLIDGATE_SECRET_KEY";

    private final String merchant;
    private final String secretKey;

    public SolidgateCredentials(String merchant, String secretKey) {
        this.merchant = requireValue(merchant, PUBLIC_KEY_VARIABLE);
        this.secretKey = requireValue(secretKey, SECRET_KEY_VARIABLE);
    }

    public static SolidgateCredentials fromEnvironment() {
        return from(System.getenv());
    }

    public static SolidgateCredentials from(Map<String, String> environment) {
        Objects.requireNonNull(environment, "environment must not be null");
        return new SolidgateCredentials(
                environment.get(PUBLIC_KEY_VARIABLE),
                environment.get(SECRET_KEY_VARIABLE));
    }

    public String merchant() {
        return merchant;
    }

    public String secretKey() {
        return secretKey;
    }

    @Override
    public String toString() {
        return "SolidgateCredentials[merchant=<redacted>, secretKey=<redacted>]";
    }

    private static String requireValue(String value, String variableName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(variableName + " environment variable must be set");
        }
        return value;
    }
}
