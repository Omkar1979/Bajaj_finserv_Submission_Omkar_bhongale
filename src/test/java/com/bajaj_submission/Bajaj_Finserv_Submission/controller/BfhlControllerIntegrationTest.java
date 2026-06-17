package com.bajaj_submission.Bajaj_Finserv_Submission.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BfhlControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /health returns UP status")
    void healthEndpoint() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("POST /bfhl processes example 1 request")
    void postBfhlExample1() throws Exception {
        String body = objectMapper.writeValueAsString(
                java.util.Map.of("data", java.util.List.of("A", "1", "22", "$", "B", "7")));

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.request_id").value("REQ-1001"))
                .andExpect(jsonPath("$.odd_numbers", hasSize(2)))
                .andExpect(jsonPath("$.odd_numbers", containsInAnyOrder("1", "7")))
                .andExpect(jsonPath("$.even_numbers", containsInAnyOrder("22")))
                .andExpect(jsonPath("$.sum").value("30"));
    }

    @Test
    @DisplayName("POST /bfhl returns 400 when X-Request-Id is missing")
    void postBfhlMissingRequestId() throws Exception {
        String body = objectMapper.writeValueAsString(
                java.util.Map.of("data", java.util.List.of("A")));

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl returns 400 when data field is missing")
    void postBfhlMissingData() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-ERR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl handles duplicates and null values")
    void postBfhlExample3() throws Exception {
        String body = """
                {"data": ["10", "10", "A", "A", "", null, "&", "5"]}
                """;

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contains_duplicates").value(true))
                .andExpect(jsonPath("$.unique_element_count").value(4))
                .andExpect(jsonPath("$.summary.valid_elements_processed").value(6))
                .andExpect(jsonPath("$.summary.invalid_elements_ignored").value(2));
    }
}
