package com.centralhospital.common.exception;

/** For 422s — the request is well-formed but violates a business rule (e.g. double-booking a doctor). */
public class BusinessRuleException extends RuntimeException {
    private final String errorCode;

    public BusinessRuleException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
