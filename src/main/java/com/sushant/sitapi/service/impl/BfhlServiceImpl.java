package com.sushant.sitapi.service.impl;

import com.sushant.sitapi.config.UserProperties;
import com.sushant.sitapi.dto.BfhlRequest;
import com.sushant.sitapi.dto.BfhlResponse;
import com.sushant.sitapi.service.BfhlService;
import com.sushant.sitapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Core business logic for the BFHL endpoint.
 *
 * <p>Responsibilities:
 * <ol>
 *   <li>Classify each token as numeric, alphabetic, or special-character.</li>
 *   <li>Split numerics into odd / even lists (strings, original order).</li>
 *   <li>Uppercase alphabetic tokens.</li>
 *   <li>Compute the numeric sum (returned as String).</li>
 *   <li>Build the concat_string via collect → reverse → alternating-case.</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BfhlServiceImpl implements BfhlService {

    private final UserProperties userProperties;

    @Override
    public BfhlResponse process(BfhlRequest request) {
        log.info("Processing BFHL request with {} tokens", request.getData().size());

        List<String> oddNumbers        = new ArrayList<>();
        List<String> evenNumbers       = new ArrayList<>();
        List<String> alphabets         = new ArrayList<>();
        List<String> specialCharacters = new ArrayList<>();
        long numericSum                = 0L;

        // ── Collect all alphabetic characters across alphabetic tokens, used for concat_string
        StringBuilder alphabeticChars = new StringBuilder();

        for (String token : request.getData()) {
            if (token == null) continue;

            if (DataUtil.isNumeric(token)) {
                classifyNumber(token, oddNumbers, evenNumbers);
                numericSum += Long.parseLong(token);

            } else if (DataUtil.isAlphabetic(token)) {
                String upper = token.toUpperCase();
                alphabets.add(upper);
                alphabeticChars.append(upper);          // collect chars for concat

            } else {
                specialCharacters.add(token);
            }
        }

        String concatString = buildConcatString(alphabeticChars.toString());

        BfhlResponse response = BfhlResponse.builder()
                .isSuccess(true)
                .userId(userProperties.getUserId())
                .email(userProperties.getEmail())
                .rollNumber(userProperties.getRollNumber())
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialCharacters)
                .sum(String.valueOf(numericSum))
                .concatString(concatString)
                .build();

        log.info("BFHL response built successfully for userId={}", response.getUserId());
        return response;
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    /**
     * Adds the token to either {@code oddNumbers} or {@code evenNumbers}.
     */
    private void classifyNumber(String token, List<String> odd, List<String> even) {
        if (DataUtil.isOdd(token)) {
            odd.add(token);
        } else {
            even.add(token);
        }
    }

    /**
     * Implements the concat_string algorithm:
     * <ol>
     *   <li>Collect all alphabetical characters from every alphabetic token (already done upstream)</li>
     *   <li>Reverse the collected string</li>
     *   <li>Apply alternating capitalisation starting with uppercase</li>
     * </ol>
     *
     * @param collected all chars from alphabetic tokens, already uppercased
     * @return the final concat_string value
     */
    private String buildConcatString(String collected) {
        if (collected.isEmpty()) return "";
        String reversed = new StringBuilder(collected).reverse().toString();
        return DataUtil.alternatingCase(reversed);
    }
}
