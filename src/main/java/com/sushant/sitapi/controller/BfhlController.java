package com.sushant.sitapi.controller;

import com.sushant.sitapi.dto.BfhlRequest;
import com.sushant.sitapi.dto.BfhlResponse;
import com.sushant.sitapi.service.BfhlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the BFHL endpoint.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Validate the incoming request body via {@code @Valid}</li>
 *   <li>Delegate all business logic to {@link BfhlService}</li>
 *   <li>Return HTTP 200 with the processed response</li>
 * </ul>
 *
 * <p>No business logic is allowed here (Clean Architecture / SRP).
 */
@Slf4j
@RestController
@RequestMapping("/bfhl")
@RequiredArgsConstructor
public class BfhlController {

    private final BfhlService bfhlService;

    /**
     * Processes mixed-type data and returns categorised results.
     *
     * @param request validated request body containing the data array
     * @return HTTP 200 with the fully-populated {@link BfhlResponse}
     */
    @PostMapping
    public ResponseEntity<BfhlResponse> process(@Valid @RequestBody BfhlRequest request) {
        log.info("POST /bfhl received");
        BfhlResponse response = bfhlService.process(request);
        return ResponseEntity.ok(response);
    }
}
