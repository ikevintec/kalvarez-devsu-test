package com.alvarez.kd.devsu.adapter.out.clientHttp;

import com.alvarez.kd.devsu.adapter.out.clientHttp.dto.ClientApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Fallback implementation for ClientFeignClient.
 * This provides graceful degradation when the client service is unavailable.
 */
@Slf4j
@Component
public class ClientFeignClientFallback implements ClientFeignClient {

    @Override
    public ClientApiResponse getClientById(Long clientId) {
        log.warn("Fallback triggered for getClientById with clientId: {}", clientId);
        
        // Return null to indicate client service is unavailable
        // The adapter will handle this appropriately
        return null;
    }
}
