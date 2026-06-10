package com.sushant.sitapi.service;

import com.sushant.sitapi.config.UserProperties;
import com.sushant.sitapi.dto.BfhlRequest;
import com.sushant.sitapi.dto.BfhlResponse;
import com.sushant.sitapi.service.impl.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link BfhlServiceImpl}.
 * Uses Mockito to stub {@link UserProperties}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BfhlServiceImpl")
class BfhlServiceImplTest {

    @Mock
    private UserProperties userProperties;

    @InjectMocks
    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        when(userProperties.getUserId()).thenReturn("sushant_kumar_yadav_17091999");
        when(userProperties.getEmail()).thenReturn("sushant@example.com");
        when(userProperties.getRollNumber()).thenReturn("21BCE1234");
    }

    // ── Example A: mixed input ───────────────────────────────────────────────

    @Test
    @DisplayName("Example A – mixed: [\"a\",\"1\",\"334\",\"4\",\"R\",\"$\"]")
    void exampleA_mixedInput() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("a", "1", "334", "4", "R", "$"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).containsExactly("1");
        assertThat(res.getEvenNumbers()).containsExactly("334", "4");
        assertThat(res.getAlphabets()).containsExactly("A", "R");
        assertThat(res.getSpecialCharacters()).containsExactly("$");
        assertThat(res.getSum()).isEqualTo("339");
        // collected chars: "AR", reversed: "RA", alternating: "Ra"
        assertThat(res.getConcatString()).isEqualTo("Ra");
    }

    // ── Example B: numbers only ──────────────────────────────────────────────

    @Test
    @DisplayName("Example B – only numbers: [\"1\",\"334\",\"4\"]")
    void exampleB_onlyNumbers() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("1", "334", "4"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).containsExactly("1");
        assertThat(res.getEvenNumbers()).containsExactly("334", "4");
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("339");
        assertThat(res.getConcatString()).isEmpty();
    }

    // ── Example C: alphabets with multi-char strings ─────────────────────────

    @Test
    @DisplayName("Example C – alphabets: [\"A\",\"ABCD\",\"DOE\"]")
    void exampleC_alphabets() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("A", "ABCD", "DOE"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).containsExactly("A", "ABCD", "DOE");
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        // collected: "AABCDDOE" → reversed: "EODDDCBAA" → alternating: "EoDdCbAa"
        assertThat(res.getConcatString()).isEqualTo("EoDdCbAa");
    }

    // ── Empty array ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Empty data array returns zeroed response")
    void emptyArray() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Collections.emptyList())
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    // ── Only alphabets ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Only alphabets – numbers empty, sum 0")
    void onlyAlphabets() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("abc", "XYZ"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getAlphabets()).containsExactly("ABC", "XYZ");
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
    }

    // ── Only special characters ──────────────────────────────────────────────

    @Test
    @DisplayName("Only special characters")
    void onlySpecialCharacters() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("$", "@", "!#"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getSpecialCharacters()).containsExactly("$", "@", "!#");
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    // ── Lower-case alphabets converted to uppercase ──────────────────────────

    @Test
    @DisplayName("Lowercase alphabets are uppercased in response")
    void lowercaseAlphabetsUppercased() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("a", "AbCd"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getAlphabets()).containsExactly("A", "ABCD");
    }

    // ── Mixed with odd/even distinction ─────────────────────────────────────

    @Test
    @DisplayName("Odd and even numbers are correctly separated")
    void oddEvenSeparation() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("2", "3", "10", "11", "0"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).containsExactly("3", "11");
        assertThat(res.getEvenNumbers()).containsExactly("2", "10", "0");
        assertThat(res.getSum()).isEqualTo("26");
    }

    // ── User identity fields ──────────────────────────────────────────────────

    @Test
    @DisplayName("Response contains correct user identity fields")
    void userIdentityFields() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Collections.emptyList())
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getUserId()).isEqualTo("sushant_kumar_yadav_17091999");
        assertThat(res.getEmail()).isEqualTo("sushant@example.com");
        assertThat(res.getRollNumber()).isEqualTo("21BCE1234");
    }

    // ── Negative numbers ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Negative numbers are correctly classified and summed")
    void negativeNumbers() {
        BfhlRequest req = BfhlRequest.builder()
                .data(Arrays.asList("-1", "-2", "3"))
                .build();

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).containsExactly("-1", "3");
        assertThat(res.getEvenNumbers()).containsExactly("-2");
        assertThat(res.getSum()).isEqualTo("0"); // -1 + -2 + 3 = 0
    }

    // ── Concat string ordering preserved ─────────────────────────────────────

    @Test
    @DisplayName("Concat string uses input order for character collection")
    void concatStringOrder() {
        BfhlRequest req = BfhlRequest.builder()
                .data(List.of("abc", "def"))
                .build();

        BfhlResponse res = service.process(req);

        // collected: "ABCDEF" → reversed: "FEDCBA" → alternating: "FeDcBa"
        assertThat(res.getConcatString()).isEqualTo("FeDcBa");
    }
}
