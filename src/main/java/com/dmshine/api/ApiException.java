package com.dmshine.api;

public class ApiException extends RuntimeException {
    private final int statusCode;
    private final Exception cause;

    public ApiException(int statusCode, String message) {
        super(message);
        cause = null;
        this.statusCode = statusCode;
    }

    public ApiException(String message, Exception cause) {
        super(message);
        this.cause = cause;
        this.statusCode = 500;
    }

    public ApiException(int statusCode, String message, Exception cause) {
        super(message);
        this.cause = cause;
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return this.statusCode;
    }

    public Exception getRootCause() {
        return this.cause;
    }
}
