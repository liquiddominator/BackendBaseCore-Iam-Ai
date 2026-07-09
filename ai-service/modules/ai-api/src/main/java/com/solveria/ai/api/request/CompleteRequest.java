package com.solveria.ai.api.request;

import jakarta.validation.constraints.NotBlank;

/** API request DTO for /complete. */
public record CompleteRequest(
        @NotBlank(message = "{validation.ai.prompt.required}") String prompt) {}
