package com.solveria.iamservice.application.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = "{validation.auth.refresh_token.required}") String refreshToken) {}
