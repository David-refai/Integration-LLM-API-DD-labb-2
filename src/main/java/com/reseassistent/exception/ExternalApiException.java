package com.reseassistent.exception;

/**
 * Thrown when an external API (Weather or Activity) returns an unexpected error
 * that is not handled by the Circuit Breaker or Retry mechanisms.
 */
public class ExternalApiException extends RuntimeException {

    private final String apiName;
    private final int statusCode;

    public ExternalApiException(String apiName, int statusCode, String message) {
        super("External API '" + apiName + "' failed with status " + statusCode + ": " + message);
        this.apiName = apiName;
        this.statusCode = statusCode;
    }

    public ExternalApiException(String apiName, String message, Throwable cause) {
        super("External API '" + apiName + "' failed: " + message, cause);
        this.apiName = apiName;
        this.statusCode = 0;
    }

    public String getApiName() {
        return apiName;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
