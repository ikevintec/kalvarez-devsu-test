package com.alvarez.kd.devsu.integration;

import com.alvarez.kd.devsu.adapter.in.web.dto.ClientRequest;
import com.alvarez.kd.devsu.adapter.in.web.dto.ClientResponse;
import com.alvarez.kd.devsu.adapter.in.web.dto.PersonRequest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for ClientController endpoints.
 * 
 * Tests the complete flow from HTTP request to database persistence
 * using a real PostgreSQL database running in a Docker container.
 * 
 * Uses @Sql to clean database before each test to ensure isolation.
 */

@Sql(scripts = "classpath:sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ClientControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldCreateClientSuccessfully() {
        ClientRequest clientRequest = createValidClientRequest("test.user.001", "John Doe Test", "TEST123456789");
        
        ResponseEntity<ClientResponse> response = restTemplate.postForEntity(
                getApiBaseUrl() + "/clients",
                clientRequest,
                ClientResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getClientId()).isEqualTo("test.user.001");
        assertThat(response.getBody().getStatus()).isTrue();
        assertThat(response.getBody().getPerson()).isNotNull();
        assertThat(response.getBody().getPerson().getName()).isEqualTo("John Doe Test");
        assertThat(response.getBody().getPerson().getIdentification()).isEqualTo("TEST123456789");
        assertThat(response.getBody().getId()).isNotNull();
    }

    @Test
    void shouldReturnValidationErrorForMissingFields() {
        ClientRequest clientRequest = new ClientRequest();
        clientRequest.setClientId("incomplete.client");
        
        ResponseEntity<String> response = restTemplate.postForEntity(
                getApiBaseUrl() + "/clients",
                clientRequest,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsAnyOf("required", "field is required", "password", "status", "person");
    }
    
    @Test
    void shouldReturnErrorForDuplicateClientId() {
        ClientRequest firstClient = createValidClientRequest("duplicate.client.001", "First User", "DUPLICATE001");
        restTemplate.postForEntity(getApiBaseUrl() + "/clients", firstClient, ClientResponse.class);

        ClientRequest secondClient = createValidClientRequest("duplicate.client.001", "Second User", "DUPLICATE002");
        ResponseEntity<String> response = restTemplate.postForEntity(
                getApiBaseUrl() + "/clients",
                secondClient,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PRECONDITION_FAILED);
        assertThat(response.getBody()).contains("clientId_already_exists");
        assertThat(response.getBody()).contains("duplicate.client.001");
    }

    @Test
    void shouldReturnErrorForDuplicatePersonIdentification() {
        ClientRequest firstClient = createValidClientRequest("first.client.001", "First User", "DUPLICATE_ID_001");
        restTemplate.postForEntity(getApiBaseUrl() + "/clients", firstClient, ClientResponse.class);

        ClientRequest secondClient = createValidClientRequest("second.client.001", "Second User", "DUPLICATE_ID_001");
        ResponseEntity<String> response = restTemplate.postForEntity(
                getApiBaseUrl() + "/clients",
                secondClient,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PRECONDITION_FAILED);
        assertThat(response.getBody()).contains("identification_already_exists");
        assertThat(response.getBody()).contains("DUPLICATE_ID_001");
    }

    @Test
    void shouldReturnErrorForInvalidPassword() {
        ClientRequest clientRequest = createValidClientRequest("weak.password.001", "Weak Pass User", "WEAK_PASS_001");
        clientRequest.setPassword("123");

        ResponseEntity<String> response = restTemplate.postForEntity(
                getApiBaseUrl() + "/clients",
                clientRequest,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PRECONDITION_FAILED);
        assertThat(response.getBody()).contains("password_not_standard");
    }

    @Test
    void shouldGetAllClientsSuccessfully() {
        ClientRequest client1 = createValidClientRequest("client.list.001", "Client One", "LIST_TEST_001");
        ClientRequest client2 = createValidClientRequest("client.list.002", "Client Two", "LIST_TEST_002");
        
        restTemplate.postForEntity(getApiBaseUrl() + "/clients", client1, ClientResponse.class);
        restTemplate.postForEntity(getApiBaseUrl() + "/clients", client2, ClientResponse.class);

        ResponseEntity<List<ClientResponse>> response = restTemplate.exchange(
                getApiBaseUrl() + "/clients",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ClientResponse>>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
        
        List<ClientResponse> clients = response.getBody();
        assertThat(clients.stream().anyMatch(c -> "client.list.001".equals(c.getClientId()))).isTrue();
        assertThat(clients.stream().anyMatch(c -> "client.list.002".equals(c.getClientId()))).isTrue();
        
        clients.forEach(client -> {
            assertThat(client.getPerson()).isNotNull();
            assertThat(client.getPerson().getName()).isNotNull();
            assertThat(client.getPerson().getIdentification()).isNotNull();
        });
    }

    @Test
    void shouldReturnEmptyListWhenNoClientsExist() {
        ResponseEntity<List<ClientResponse>> response = restTemplate.exchange(
                getApiBaseUrl() + "/clients",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ClientResponse>>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void shouldHaveCleanDatabaseStateForEachTest() {
        ResponseEntity<List<ClientResponse>> initialResponse = restTemplate.exchange(
                getApiBaseUrl() + "/clients",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ClientResponse>>() {}
        );

        assertThat(initialResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(initialResponse.getBody()).isEmpty();

        ClientRequest clientRequest = createValidClientRequest("cleanup.test.001", "Cleanup Test User", "CLEANUP_001");
        ResponseEntity<ClientResponse> createResponse = restTemplate.postForEntity(
                getApiBaseUrl() + "/clients",
                clientRequest,
                ClientResponse.class
        );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().getClientId()).isEqualTo("cleanup.test.001");

        ResponseEntity<List<ClientResponse>> afterCreateResponse = restTemplate.exchange(
                getApiBaseUrl() + "/clients",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ClientResponse>>() {}
        );
        
        assertThat(afterCreateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(afterCreateResponse.getBody()).hasSize(1);
        assertThat(afterCreateResponse.getBody().get(0).getClientId()).isEqualTo("cleanup.test.001");


    }

    /**
     * Helper method to create a valid ClientRequest with all required fields
     * 
     * Required fields validation:
     * ClientRequest: clientId (@NotNull), password (@NotNull), status (@NotNull), person (@NotNull)
     * PersonRequest: name (@NotNull), gender (@NotNull), age (@NotNull), identification (@NotNull), address (@NotNull), phone (@NotNull)
     */
    private ClientRequest createValidClientRequest(String clientId, String personName, String identification) {
        PersonRequest person = new PersonRequest();
        person.setName(personName);                    // @NotNull - required
        person.setGender("Male");                      // @NotNull - required  
        person.setAge(30);                             // @NotNull - required
        person.setIdentification(identification);      // @NotNull - required
        person.setAddress("Test Address 123");         // @NotNull - required
        person.setPhone("555-0000");                   // @NotNull - required

        ClientRequest clientRequest = new ClientRequest();
        clientRequest.setClientId(clientId);           // @NotNull - required
        clientRequest.setPassword("ValidPass123@");    // @NotNull - required (must meet password policy)
        clientRequest.setStatus(true);                 // @NotNull - required
        clientRequest.setPerson(person);               // @NotNull - required

        return clientRequest;
    }
}
