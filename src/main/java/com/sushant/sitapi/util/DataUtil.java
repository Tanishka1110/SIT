package com.sushant.sitapi.util;

import lombok.experimental.UtilityClass;

/**
 * Pure static helper methods for token classification and string manipulation.
 * All methods are stateless and side-effect-free.
 */
@UtilityClass
public class DataUtil {

    /**
     * Returns {@code true} if every character in {@code token} is a digit (0-9).
     * Handles negative numbers by allowing a leading minus sign.
     *
     * @param token the string to test
     * @return true if the token represents a valid integer (positive or negative)
     */
    public boolean isNumeric(String token) {
        if (token == null || token.isEmpty()) return false;
        int start = token.charAt(0) == '-' ? 1 : 0;
        if (start == token.length()) return false; // bare "-"
        for (int i = start; i < token.length(); i++) {
            if (!Character.isDigit(token.charAt(i))) return false;
        }
        return true;
    }

    /**
     * Returns {@code true} if every character in {@code token} is a letter (a-z, A-Z).
     *
     * @param token the string to test
     * @return true if the token is purely alphabetic
     */
    public boolean isAlphabetic(String token) {
        if (token == null || token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Returns {@code true} if the numeric value represented by {@code token} is odd.
     * Assumes {@link #isNumeric(String)} has already returned {@code true}.
     *
     * @param token a numeric string
     * @return true if the absolute value is odd
     */
    public boolean isOdd(String token) {
        long value = Long.parseLong(token);
        return Math.abs(value) % 2 != 0;
    }

    /**
     * Applies alternating capitalisation to {@code input}, starting with uppercase.
     * <pre>
     *   "EODDDCBAA" → "EoDdCbAa"
     * </pre>
     *
     * @param input the string to transform
     * @return alternating-case version of the input
     */
    public String alternatingCase(String input) {
        if (input == null || input.isEmpty()) return input;
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            sb.append(i % 2 == 0 ? Character.toUpperCase(c) : Character.toLowerCase(c));
        }
        return sb.toString();
    }
}
