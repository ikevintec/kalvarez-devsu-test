package com.alvarez.kd.devsu.adapter.in.event;

import com.alvarez.kd.devsu.application.port.in.AccountEventPort;
import com.alvarez.kd.devsu.domain.events.AccountEvent;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@AllArgsConstructor
public class AccountEventListener {
    
    private final AccountEventPort accountEventPort;
    

    
    @EventListener
    @Async
    public void handleAccountEvent(AccountEvent event) {
        log.debug("Received account event for client: {} with type: {}", event.clientId(), event.eventType());
        try {
            accountEventPort.handleAccountEvent(event.clientId(), event.eventType());
        } catch (Exception e) {
            log.error("Error handling account event: {}", e.getMessage());
        }
    }
}
