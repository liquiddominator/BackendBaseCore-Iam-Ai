package com.solveria.iamservice.application.model;

import com.solveria.iamservice.application.exception.LocalizedValidationException;

public enum UserScopeType {
    GLOBAL,
    BRANCH;

    public static UserScopeType from(String value) {
        if (value == null || value.isBlank()) {
            throw new LocalizedValidationException("IAM_SCOPE_TYPE_REQUIRED");
        }
        try {
            return UserScopeType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new LocalizedValidationException("IAM_SCOPE_TYPE_INVALID");
        }
    }
}
