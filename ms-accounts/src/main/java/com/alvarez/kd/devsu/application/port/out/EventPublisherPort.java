package com.alvarez.kd.devsu.application.port.out;

import com.alvarez.kd.devsu.domain.ClientAccountCountEvent;

public interface EventPublisherPort {
    
    void publishClientAccountCountEvent(ClientAccountCountEvent event);
}
