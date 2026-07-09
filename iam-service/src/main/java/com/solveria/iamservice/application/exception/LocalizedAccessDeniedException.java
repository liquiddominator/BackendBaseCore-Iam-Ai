package com.solveria.iamservice.application.exception;

import org.springframework.security.access.AccessDeniedException;

public class LocalizedAccessDeniedException extends AccessDeniedException {

    private final String errorCode;

    public LocalizedAccessDeniedException(String errorCode) {
        super(errorCode);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
