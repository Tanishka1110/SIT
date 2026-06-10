package com.sushant.sitapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Outgoing response body for {@code POST /bfhl}.
 * Numbers are always returned as Strings per the API specification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfhlResponse {

    /** Whether processing completed successfully */
    @JsonProperty("is_success")
    private boolean isSuccess;

    /** Derived user id: fullname_ddmmyyyy (lowercase) */
    @JsonProperty("user_id")
    private String userId;

    /** Contact email of the developer */
    @JsonProperty("email")
    private String email;

    /** Institution roll number */
    @JsonProperty("roll_number")
    private String rollNumber;

    /** Odd numeric values from input, preserved as strings in original order */
    @JsonProperty("odd_numbers")
    private List<String> oddNumbers;

    /** Even numeric values from input, preserved as strings in original order */
    @JsonProperty("even_numbers")
    private List<String> evenNumbers;

    /** Alphabetic strings from input, converted to uppercase */
    @JsonProperty("alphabets")
    private List<String> alphabets;

    /** Tokens that are neither purely numeric nor purely alphabetic */
    @JsonProperty("special_characters")
    private List<String> specialCharacters;

    /**
     * Sum of all numeric values in the input, returned as a String.
     * Returns "0" when no numbers are present.
     */
    @JsonProperty("sum")
    private String sum;

    /**
     * Derived concat string: collect all alphabetical chars, reverse, then
     * apply alternating capitalisation starting with uppercase.
     */
    @JsonProperty("concat_string")
    private String concatString;
}
