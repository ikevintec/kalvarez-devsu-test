package com.alvarez.kd.devsu.integration.kafka;

import com.alvarez.kd.devsu.adapter.in.web.dto.ClientAccountCountEvent;
import com.alvarez.kd.devsu.adapter.out.persistence.entity.ClientEntity;
import com.alvarez.kd.devsu.adapter.out.persistence.repository.ClientRepository;
import com.alvarez.kd.devsu.integration.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.assertj.core.api.Assertions.assertThat;

public class ClientAccountEventListenerIntegrationTest extends AbstractIntegrationTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"))
            .withReuse(true);

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @DynamicPropertySource
    static void configureKafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.consumer.group-id", () -> "ms-clients-group");
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
        registry.add("spring.kafka.consumer.key-deserializer", () -> "org.apache.kafka.common.serialization.StringDeserializer");
        registry.add("spring.kafka.consumer.value-deserializer", () -> "org.apache.kafka.common.serialization.StringDeserializer");
        registry.add("spring.kafka.producer.key-serializer", () -> "org.apache.kafka.common.serialization.StringSerializer");
        registry.add("spring.kafka.producer.value-serializer", () -> "org.apache.kafka.common.serialization.StringSerializer");
    }

    @Test
    void shouldUpdateClientActiveAccountsWhenReceivingKafkaEvent() throws Exception {
        Long clientId = 1L;
        Integer newActiveAccountsCount = 5;
        
        Optional<ClientEntity> clientBefore = clientRepository.findById(clientId);
        assertThat(clientBefore).isPresent();
        assertThat(clientBefore.get().getActiveAccounts()).isEqualTo(1);

        ClientAccountCountEvent event = ClientAccountCountEvent.builder()
                .clientId(clientId)
                .activeAccountsCount(newActiveAccountsCount)
                .eventTimestamp(LocalDateTime.now())
                .eventType("ACCOUNT_CREATED")
                .build();

        String eventJson = objectMapper.writeValueAsString(event);
        kafkaTemplate.send("client-account-count-events", eventJson).get(10, TimeUnit.SECONDS);

        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            Optional<ClientEntity> updatedClient = clientRepository.findById(clientId);
            assertThat(updatedClient).isPresent();
            assertThat(updatedClient.get().getActiveAccounts()).isEqualTo(newActiveAccountsCount);
        });
    }
}
