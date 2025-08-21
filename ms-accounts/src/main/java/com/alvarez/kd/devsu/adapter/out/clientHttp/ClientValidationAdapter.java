package com.alvarez.kd.devsu.adapter.out.clientHttp;

import com.alvarez.kd.devsu.adapter.out.clientHttp.dto.ClientApiResponse;
import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;
import com.alvarez.kd.devsu.common.ClientAdapter;

import org.springframework.cache.annotation.Cacheable;

import feign.FeignException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@ClientAdapter
@AllArgsConstructor
public class ClientValidationAdapter implements ClientValidationPort {

    private final ClientFeignClient clientFeignClient;



    @Override
    @Cacheable(value = "client-validation", key = "'exists-active-' + #clientId")
    public boolean existsAndIsActive(Long clientId) {
        log.debug("Validating client {} existence and status (cache miss - calling external service)", clientId);
        try {
            ClientApiResponse clientResponse = clientFeignClient.getClientById(clientId);
            
            if (clientResponse == null) {
                log.warn("Client service unavailable for clientId: {}", clientId);
                return false;
            }
            
            boolean isActive = clientResponse.getStatus() != null && clientResponse.getStatus();
            log.debug("Client {} exists and is active: {}", clientId, isActive);
            
            return isActive;
            
        } catch (FeignException.NotFound e) {
            log.debug("Client with ID {} not found", clientId);
            return false;
        } catch (FeignException e) {
            log.error("Error validating client {}: {} - {}", clientId, e.status(), e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Unexpected error validating client {}: {}", clientId, e.getMessage());
            return false;
        }
    }

    @Override
    @Cacheable(value = "client-validation", key = "'client-info-' + #clientId")
    public ClientInfo getClientInfo(Long clientId) {
        log.debug("Getting client {} information (cache miss - calling external service)", clientId);
        try {
            ClientApiResponse clientResponse = clientFeignClient.getClientById(clientId);
            
            if (clientResponse == null) {
                log.warn("Client service unavailable for clientId: {}", clientId);
                return null;
            }
            
            String clientName = clientResponse.getPerson() != null ? 
                               clientResponse.getPerson().getName() : "Unknown";
            
            return new ClientInfo(
                clientResponse.getId(),
                clientResponse.getClientId(),
                clientResponse.getStatus(),
                clientName
            );
            
        } catch (FeignException.NotFound e) {
            log.debug("Client with ID {} not found", clientId);
            return null;
        } catch (FeignException e) {
            log.error("Error getting client info {}: {} - {}", clientId, e.status(), e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error getting client info {}: {}", clientId, e.getMessage());
            return null;
        }
    }
}
