package com.sushant.sitapi.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link DataUtil}.
 */
@DisplayName("DataUtil")
class DataUtilTest {

    // ── isNumeric ────────────────────────────────────────────────────────────

    @ParameterizedTest(name = "isNumeric(\"{0}\") = true")
    @ValueSource(strings = {"0", "1", "334", "4", "-5", "1000000"})
    @DisplayName("isNumeric: valid integers")
    void isNumeric_positive(String token) {
        assertThat(DataUtil.isNumeric(token)).isTrue();
    }

    @ParameterizedTest(name = "isNumeric(\"{0}\") = false")
    @ValueSource(strings = {"a", "A", "12a", "$", "", "3.14", " "})
    @DisplayName("isNumeric: non-numeric tokens")
    void isNumeric_negative(String token) {
        assertThat(DataUtil.isNumeric(token)).isFalse();
    }

    @Test
    @DisplayName("isNumeric: null returns false")
    void isNumeric_null() {
        assertThat(DataUtil.isNumeric(null)).isFalse();
    }

    @Test
    @DisplayName("isNumeric: bare minus sign returns false")
    void isNumeric_bareMinus() {
        assertThat(DataUtil.isNumeric("-")).isFalse();
    }

    // ── isAlphabetic ─────────────────────────────────────────────────────────

    @ParameterizedTest(name = "isAlphabetic(\"{0}\") = true")
    @ValueSource(strings = {"a", "A", "abc", "ABC", "AbCd"})
    @DisplayName("isAlphabetic: valid alphabetic tokens")
    void isAlphabetic_positive(String token) {
        assertThat(DataUtil.isAlphabetic(token)).isTrue();
    }

    @ParameterizedTest(name = "isAlphabetic(\"{0}\") = false")
    @ValueSource(strings = {"1", "a1", "$", "A B", ""})
    @DisplayName("isAlphabetic: non-alphabetic tokens")
    void isAlphabetic_negative(String token) {
        assertThat(DataUtil.isAlphabetic(token)).isFalse();
    }

    @Test
    @DisplayName("isAlphabetic: null returns false")
    void isAlphabetic_null() {
        assertThat(DataUtil.isAlphabetic(null)).isFalse();
    }

    // ── isOdd ────────────────────────────────────────────────────────────────

    @ParameterizedTest(name = "isOdd(\"{0}\") = true")
    @ValueSource(strings = {"1", "3", "335", "-1", "-7"})
    @DisplayName("isOdd: odd numbers")
    void isOdd_positive(String token) {
        assertThat(DataUtil.isOdd(token)).isTrue();
    }

    @ParameterizedTest(name = "isOdd(\"{0}\") = false")
    @ValueSource(strings = {"0", "2", "334", "4", "-2"})
    @DisplayName("isOdd: even numbers return false")
    void isOdd_negative(String token) {
        assertThat(DataUtil.isOdd(token)).isFalse();
    }

    // ── alternatingCase ──────────────────────────────────────────────────────

    @Test
    @DisplayName("alternatingCase: EODDDCBAA → EoDdCbAa")
    void alternatingCase_example() {
        assertThat(DataUtil.alternatingCase("EODDDCBAA")).isEqualTo("EoDdCbAa");
    }

    @Test
    @DisplayName("alternatingCase: single char")
    void alternatingCase_singleChar() {
        assertThat(DataUtil.alternatingCase("a")).isEqualTo("A");
    }

    @Test
    @DisplayName("alternatingCase: empty string returns empty")
    void alternatingCase_empty() {
        assertThat(DataUtil.alternatingCase("")).isEqualTo("");
    }

    @Test
    @DisplayName("alternatingCase: null returns null")
    void alternatingCase_null() {
        assertThat(DataUtil.alternatingCase(null)).isNull();
    }
}
