package com.alvarez.kd.devsu.application.port.out;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.Getter;

/**
 * Port for validating clients from external microservice.
 * This port defines the contract for client validation operations.
 */
public interface ClientValidationPort {
    
    /**
     * Validates if a client exists by their ID.
     * 
     * @param clientId The ID of the client to validate
     * @return true if the client exists and is active, false otherwise
     */
    boolean existsAndIsActive(Long clientId);
    
    /**
     * Gets client information by ID.
     * 
     * @param clientId The ID of the client to retrieve
     * @return ClientInfo if found, null if not found
     */
    ClientInfo getClientInfo(Long clientId);
    
    /**
     * Simple DTO to represent client information for validation purposes.
     */
    @Data
    class ClientInfo {
        private final Long id;
        private final String clientId;
        private final Boolean status;
        private final String clientName;
        
        @JsonCreator
        public ClientInfo(@JsonProperty("id") Long id, 
                         @JsonProperty("clientId") String clientId, 
                         @JsonProperty("status") Boolean status, 
                         @JsonProperty("clientName") String clientName) {
            this.id = id;
            this.clientId = clientId;
            this.status = status;
            this.clientName = clientName;
        }
    }
}
