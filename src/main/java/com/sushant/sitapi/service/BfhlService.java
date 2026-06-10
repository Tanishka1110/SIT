package com.sushant.sitapi.service;

import com.sushant.sitapi.dto.BfhlRequest;
import com.sushant.sitapi.dto.BfhlResponse;

/**
 * Contract for BFHL data-processing business logic.
 * Implementations must be injected via constructor (no field injection).
 */
public interface BfhlService {

    /**
     * Processes the incoming data array and returns a fully-populated response.
     *
     * @param request the validated request containing the data array
     * @return {@link BfhlResponse} with is_success=true and all computed fields
     */
    BfhlResponse process(BfhlRequest request);
}
