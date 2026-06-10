package com.sushant.sitapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sushant.sitapi.dto.BfhlRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link BfhlController} using MockMvc.
 * Loads full Spring context to verify end-to-end request/response handling.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("BfhlController Integration Tests")
class BfhlControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Helper ───────────────────────────────────────────────────────────────

    private ResultActions postBfhl(Object body) throws Exception {
        return mockMvc.perform(
                post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body))
        );
    }

    // ── Example A ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – Example A: mixed input returns HTTP 200")
    void exampleA_returns200() throws Exception {
        BfhlRequest req = new BfhlRequest(Arrays.asList("a", "1", "334", "4", "R", "$"));

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.odd_numbers", contains("1")))
                .andExpect(jsonPath("$.even_numbers", contains("334", "4")))
                .andExpect(jsonPath("$.alphabets", contains("A", "R")))
                .andExpect(jsonPath("$.special_characters", contains("$")))
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value("Ra"));
    }

    // ── Example B ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – Example B: numbers only")
    void exampleB_numbersOnly() throws Exception {
        BfhlRequest req = new BfhlRequest(Arrays.asList("1", "334", "4"));

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.odd_numbers", contains("1")))
                .andExpect(jsonPath("$.even_numbers", contains("334", "4")))
                .andExpect(jsonPath("$.alphabets").isArray())
                .andExpect(jsonPath("$.alphabets").isEmpty())
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value(""));
    }

    // ── Example C ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – Example C: concat_string algorithm")
    void exampleC_concatString() throws Exception {
        BfhlRequest req = new BfhlRequest(Arrays.asList("A", "ABCD", "DOE"));

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alphabets", contains("A", "ABCD", "DOE")))
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.concat_string").value("EoDdCbAa"));
    }

    // ── Empty array ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – empty data array returns zeroed response")
    void emptyArray_returnsZeroedResponse() throws Exception {
        BfhlRequest req = new BfhlRequest(Collections.emptyList());

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.odd_numbers").isEmpty())
                .andExpect(jsonPath("$.even_numbers").isEmpty())
                .andExpect(jsonPath("$.alphabets").isEmpty())
                .andExpect(jsonPath("$.special_characters").isEmpty())
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.concat_string").value(""));
    }

    // ── Null request body ─────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – missing body returns HTTP 400")
    void nullBody_returns400() throws Exception {
        mockMvc.perform(
                post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        // no body
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    // ── Null data field ───────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – null data field returns HTTP 400 with validation error")
    void nullDataField_returns400() throws Exception {
        mockMvc.perform(
                post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": null}")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false))
                .andExpect(jsonPath("$.details.data").exists());
    }

    // ── Invalid JSON ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – malformed JSON returns HTTP 400")
    void malformedJson_returns400() throws Exception {
        mockMvc.perform(
                post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not valid json }")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    // ── Only special characters ───────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – only special characters")
    void onlySpecialCharacters() throws Exception {
        BfhlRequest req = new BfhlRequest(Arrays.asList("$", "@", "!#"));

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.special_characters", hasItems("$", "@", "!#")))
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.concat_string").value(""));
    }

    // ── Only alphabets ────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – only alphabets, sum is 0")
    void onlyAlphabets() throws Exception {
        BfhlRequest req = new BfhlRequest(List.of("hello", "WORLD"));

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alphabets", hasItems("HELLO", "WORLD")))
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.odd_numbers").isEmpty())
                .andExpect(jsonPath("$.even_numbers").isEmpty());
    }

    // ── Response always includes identity fields ──────────────────────────────

    @Test
    @DisplayName("POST /bfhl – response always contains identity fields")
    void responseContainsIdentityFields() throws Exception {
        BfhlRequest req = new BfhlRequest(Collections.emptyList());

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").isNotEmpty())
                .andExpect(jsonPath("$.email").isNotEmpty())
                .andExpect(jsonPath("$.roll_number").isNotEmpty());
    }

    // ── Numbers returned as strings ───────────────────────────────────────────

    @Test
    @DisplayName("POST /bfhl – numbers in response are strings")
    void numbersReturnedAsStrings() throws Exception {
        BfhlRequest req = new BfhlRequest(List.of("7", "10"));

        postBfhl(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.odd_numbers[0]").isString())
                .andExpect(jsonPath("$.even_numbers[0]").isString())
                .andExpect(jsonPath("$.sum").isString());
    }
}
