package com.solveria.ai.bootstrap;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AiServiceI18nIntegrationTest {

    @Autowired private MockMvc mvc;

    @Test
    void validationError_usesSpanishMessages() throws Exception {
        mvc.perform(
                        post("/api/v1/ai/complete")
                                .header(HttpHeaders.ACCEPT_LANGUAGE, "es")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"prompt\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Error de validación"))
                .andExpect(jsonPath("$.details[0]").value("prompt: El prompt es obligatorio"));
    }

    @Test
    void validationError_usesGermanMessages() throws Exception {
        mvc.perform(
                        post("/api/v1/ai/rag/qa")
                                .header(HttpHeaders.ACCEPT_LANGUAGE, "de")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"question\":\"\",\"namespace\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Validierungsfehler"))
                .andExpect(
                        jsonPath("$.details")
                                .value(
                                        containsInAnyOrder(
                                                "question: Die Frage ist erforderlich",
                                                "namespace: Der Namespace ist erforderlich")));
    }
}
