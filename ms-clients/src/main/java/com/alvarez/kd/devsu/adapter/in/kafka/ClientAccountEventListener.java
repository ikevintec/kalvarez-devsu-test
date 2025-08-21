package com.alvarez.kd.devsu.adapter.in.kafka;

import com.alvarez.kd.devsu.adapter.in.web.dto.ClientAccountCountEvent;
import com.alvarez.kd.devsu.application.port.in.ClientEventPort;
import com.alvarez.kd.devsu.common.WebAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@WebAdapter
@AllArgsConstructor
public class ClientAccountEventListener {

    private final ClientEventPort clientEventPort;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "client-account-count-events", groupId = "ms-clients-group")
    @Transactional
    public void handleAccountCountEvent(String eventJson) {
        try {
            log.info("Received account count event: {}", eventJson);
            
            ClientAccountCountEvent event = objectMapper.readValue(eventJson, ClientAccountCountEvent.class);
            
            clientEventPort.updateActiveAccounts(event.getClientId(), event.getActiveAccountsCount());
            
            log.info("Successfully updated active accounts count for client: {} to: {}", 
                    event.getClientId(), event.getActiveAccountsCount());
            
        } catch (Exception e) {
            log.error("Error processing account count event: {}", eventJson, e);
            throw new RuntimeException("Failed to process account count event", e);
        }
    }
}
