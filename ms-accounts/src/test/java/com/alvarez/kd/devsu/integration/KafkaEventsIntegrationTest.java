package com.alvarez.kd.devsu.integration;

import com.alvarez.kd.devsu.adapter.in.web.dto.AccountCreateRequest;
import com.alvarez.kd.devsu.common.enums.AccountType;
import com.alvarez.kd.devsu.domain.ClientAccountCountEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.web.servlet.MockMvc;
import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class KafkaEventsIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientValidationPort clientValidationPort;

    private KafkaConsumer<String, ClientAccountCountEvent> consumer;

    @BeforeEach
    void setUp() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + UUID.randomUUID().toString());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ClientAccountCountEvent.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        
        consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Arrays.asList("client-account-count-events"));
    }

    @Test
    void shouldPublishEventWhenAccountIsCreated() throws Exception {
        Long clientId = 100L;
        
        when(clientValidationPort.existsAndIsActive(clientId)).thenReturn(true);

        AccountCreateRequest accountRequest = new AccountCreateRequest();
        accountRequest.setAccountNumber("TEST-KAFKA-001");
        accountRequest.setAccountType(AccountType.SAVINGS);
        accountRequest.setInitialBalance(BigDecimal.valueOf(1500.00));
        accountRequest.setStatus(true);
        accountRequest.setClientId(clientId);

        mockMvc.perform(post("/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accountRequest)))
                .andExpect(status().isCreated());

        ConsumerRecords<String, ClientAccountCountEvent> records = consumer.poll(Duration.ofSeconds(10));

        assertFalse(records.isEmpty(), "Should have received at least one message");
        
        ClientAccountCountEvent event = null;
        for (ConsumerRecord<String, ClientAccountCountEvent> record : records) {
            if (record.value().clientId().equals(100L)) {
                event = record.value();
                break;
            }
        }

        assertNotNull(event, "Should have received event for client 100");
        assertEquals(100L, event.clientId());
        assertEquals("ACCOUNT_CREATED", event.eventType());
        assertTrue(event.activeAccountsCount() > 0);
        assertNotNull(event.eventTimestamp());
    }
}
