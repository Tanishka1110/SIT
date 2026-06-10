package com.sushant.sitapi.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Incoming request body for {@code POST /bfhl}.
 * The {@code data} field is required and must not be null.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfhlRequest {

    /**
     * Array of mixed-type strings (numbers, alphabets, special characters).
     * Must not be null; an empty list is acceptable.
     */
    @NotNull(message = "data field must not be null")
    private List<String> data;
}
