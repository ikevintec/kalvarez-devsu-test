package com.alvarez.kd.devsu.adapter.out.messaging;

import com.alvarez.kd.devsu.application.port.out.EventPublisherPort;
import com.alvarez.kd.devsu.common.MessagingAdapter;
import com.alvarez.kd.devsu.domain.ClientAccountCountEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

@Slf4j
@MessagingAdapter
public class KafkaEventPublisher implements EventPublisherPort {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicName;
    
    public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                              @Value("${kafka.topics.client-account-count}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }
    
    @Override
    public void publishClientAccountCountEvent(ClientAccountCountEvent event) {
        try {
            String key = "client-" + event.clientId();
            
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topicName, key, event);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Event sent successfully for client {} to topic {} with key {}", 
                            event.clientId(), topicName, key);
                } else {
                    log.error("Failed to send event for client {} to topic {}: {}", 
                            event.clientId(), topicName, ex.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error publishing event to Kafka for client {}: {}", event.clientId(), e.getMessage());
        }
    }
}
