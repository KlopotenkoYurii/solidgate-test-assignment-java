package com.klopotenko.solidgate.api;

public final class SolidgateApiException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public SolidgateApiException(int statusCode, String responseBody) {
        super("Solidgate API request failed with HTTP " + statusCode);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int statusCode() {
        return statusCode;
    }

    public String responseBody() {
        return responseBody;
    }
}
