package com.solveria.iamservice.application.exception;

public class LocalizedValidationException extends IllegalArgumentException {

    private final String errorCode;

    public LocalizedValidationException(String errorCode) {
        super(errorCode);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
