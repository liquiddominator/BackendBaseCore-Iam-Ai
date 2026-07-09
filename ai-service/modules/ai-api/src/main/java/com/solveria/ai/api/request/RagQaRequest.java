package com.solveria.ai.api.request;

import jakarta.validation.constraints.NotBlank;

/** API request for POST /ai/rag/qa. */
public record RagQaRequest(
        @NotBlank(message = "{validation.ai.question.required}") String question,
        @NotBlank(message = "{validation.ai.namespace.required}") String namespace) {}
