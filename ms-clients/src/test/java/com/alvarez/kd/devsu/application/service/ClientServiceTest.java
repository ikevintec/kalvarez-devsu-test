package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.out.ClientOperationsPort;
import com.alvarez.kd.devsu.domain.Client;
import com.alvarez.kd.devsu.domain.Person;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientOperationsPort clientOperationsPort;
    
    @Mock
    private PasswordEncoder passwordEncoder;

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        clientService = new ClientService(clientOperationsPort, passwordEncoder);
    }

    @Test
    void shouldFindAllClientsSuccessfully() {
        List<Client> expectedClients = Arrays.asList(
                createValidClient(1L, "client.one", "CLIENT_ONE_ID"),
                createValidClient(2L, "client.two", "CLIENT_TWO_ID")
        );
        when(clientOperationsPort.findAll()).thenReturn(expectedClients);

        List<Client> actualClients = clientService.findAll();

        assertThat(actualClients).isNotNull();
        assertThat(actualClients).hasSize(2);
        assertThat(actualClients).isEqualTo(expectedClients);
        verify(clientOperationsPort).findAll();
    }

    @Test
    void shouldCreateClientSuccessfully() {
        Client clientToCreate = createValidClient(null, "new.client", "NEW_CLIENT_ID");
        Client savedClient = createValidClient(1L, "new.client", "NEW_CLIENT_ID");
        
        when(clientOperationsPort.existsByClientId("new.client")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("NEW_CLIENT_ID")).thenReturn(false);
        when(clientOperationsPort.save(clientToCreate)).thenReturn(savedClient);

        Client result = clientService.create(clientToCreate);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getClientId()).isEqualTo("new.client");
        
        verify(clientOperationsPort).existsByClientId("new.client");
        verify(clientOperationsPort).existsByPersonIdentification("NEW_CLIENT_ID");
        verify(clientOperationsPort).save(clientToCreate);
    }

    @Test
    void shouldThrowExceptionWhenCreatingClientWithDuplicateClientId() {
        Client clientToCreate = createValidClient(null, "duplicate.client", "UNIQUE_ID");
        when(clientOperationsPort.existsByClientId("duplicate.client")).thenReturn(true);

        assertThatThrownBy(() -> clientService.create(clientToCreate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("ClientId duplicate.client already exists")
                .extracting("errorCode").isEqualTo("clientId_already_exists");

        verify(clientOperationsPort).existsByClientId("duplicate.client");
        verify(clientOperationsPort, never()).existsByPersonIdentification(anyString());
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingClientWithDuplicatePersonIdentification() {
        Client clientToCreate = createValidClient(null, "unique.client", "DUPLICATE_ID");
        when(clientOperationsPort.existsByClientId("unique.client")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("DUPLICATE_ID")).thenReturn(true);

        assertThatThrownBy(() -> clientService.create(clientToCreate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Identification DUPLICATE_ID already exists")
                .extracting("errorCode").isEqualTo("identification_already_exists");

        verify(clientOperationsPort).existsByClientId("unique.client");
        verify(clientOperationsPort).existsByPersonIdentification("DUPLICATE_ID");
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingClientWithInvalidPassword() {
        Client clientToCreate = createValidClient(null, "password.test", "PASSWORD_TEST_ID");
        clientToCreate.setPassword("weak123");

        when(clientOperationsPort.existsByClientId("password.test")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("PASSWORD_TEST_ID")).thenReturn(false);

        assertThatThrownBy(() -> clientService.create(clientToCreate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Password must be at least 8 characters")
                .extracting("errorCode").isEqualTo("password_not_standard");

        verify(clientOperationsPort).existsByClientId("password.test");
        verify(clientOperationsPort).existsByPersonIdentification("PASSWORD_TEST_ID");
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldHandleClientCreationWithNullPersonGracefully() {
        Client clientToCreate = createValidClient(null, "null.person.client", "SOME_ID");
        clientToCreate.setPerson(null);

        when(clientOperationsPort.existsByClientId("null.person.client")).thenReturn(false);
        when(clientOperationsPort.save(clientToCreate)).thenReturn(clientToCreate);

        Client result = clientService.create(clientToCreate);

        assertThat(result).isNotNull();
        assertThat(result.getPerson()).isNull();

        verify(clientOperationsPort).existsByClientId("null.person.client");
        verify(clientOperationsPort, never()).existsByPersonIdentification(anyString());
        verify(clientOperationsPort).save(clientToCreate);
    }

    @Test
    void shouldUpdateClientSuccessfully() {
        Long clientId = 1L;
        Client existingClient = createValidClient(clientId, "existing.client", "EXISTING_ID");
        Client clientToUpdate = createValidClient(null, "updated.client", "UPDATED_ID");
        Client savedClient = createValidClient(clientId, "updated.client", "UPDATED_ID");

        when(clientOperationsPort.findById(clientId)).thenReturn(existingClient);
        when(clientOperationsPort.existsByClientIdExcludingId("updated.client", clientId)).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentificationExcludingId("UPDATED_ID", clientId)).thenReturn(false);
        when(clientOperationsPort.save(any(Client.class))).thenReturn(savedClient);

        Client result = clientService.update(clientId, clientToUpdate);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(clientId);
        assertThat(result.getClientId()).isEqualTo("updated.client");
        assertThat(result.getPerson().getIdentification()).isEqualTo("UPDATED_ID");

        verify(clientOperationsPort).findById(clientId);
        verify(clientOperationsPort).existsByClientIdExcludingId("updated.client", clientId);
        verify(clientOperationsPort).existsByPersonIdentificationExcludingId("UPDATED_ID", clientId);
        verify(clientOperationsPort).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentClient() {
        Long clientId = 999L;
        Client clientToUpdate = createValidClient(null, "non.existent", "NON_EXISTENT_ID");

        when(clientOperationsPort.findById(clientId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> clientService.update(clientId, clientToUpdate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Client with ID 999 not found")
                .extracting("errorCode").isEqualTo("client_not_found");

        verify(clientOperationsPort).findById(clientId);
        verify(clientOperationsPort, never()).existsByClientIdExcludingId(anyString(), anyLong());
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingClientWithDuplicateClientId() {
        Long clientId = 1L;
        Client existingClient = createValidClient(clientId, "existing.client", "EXISTING_ID");
        Client clientToUpdate = createValidClient(null, "duplicate.client", "UNIQUE_ID");

        when(clientOperationsPort.findById(clientId)).thenReturn(existingClient);
        when(clientOperationsPort.existsByClientIdExcludingId("duplicate.client", clientId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> clientService.update(clientId, clientToUpdate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("ClientId duplicate.client already exists")
                .extracting("errorCode").isEqualTo("clientId_already_exists");

        verify(clientOperationsPort).findById(clientId);
        verify(clientOperationsPort).existsByClientIdExcludingId("duplicate.client", clientId);
        verify(clientOperationsPort, never()).existsByPersonIdentificationExcludingId(anyString(), anyLong());
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingClientWithDuplicatePersonIdentification() {
        Long clientId = 1L;
        Client existingClient = createValidClient(clientId, "existing.client", "EXISTING_ID");
        Client clientToUpdate = createValidClient(null, "unique.client", "DUPLICATE_ID");

        when(clientOperationsPort.findById(clientId)).thenReturn(existingClient);
        when(clientOperationsPort.existsByClientIdExcludingId("unique.client", clientId)).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentificationExcludingId("DUPLICATE_ID", clientId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> clientService.update(clientId, clientToUpdate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Identification DUPLICATE_ID already exists")
                .extracting("errorCode").isEqualTo("identification_already_exists");

        verify(clientOperationsPort).findById(clientId);
        verify(clientOperationsPort).existsByClientIdExcludingId("unique.client", clientId);
        verify(clientOperationsPort).existsByPersonIdentificationExcludingId("DUPLICATE_ID", clientId);
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingClientWithInvalidPassword() {
        Long clientId = 1L;
        Client existingClient = createValidClient(clientId, "existing.client", "EXISTING_ID");
        Client clientToUpdate = createValidClient(null, "password.update.test", "PASSWORD_UPDATE_ID");
        clientToUpdate.setPassword("invalid");

        when(clientOperationsPort.findById(clientId)).thenReturn(existingClient);
        when(clientOperationsPort.existsByClientIdExcludingId("password.update.test", clientId)).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentificationExcludingId("PASSWORD_UPDATE_ID", clientId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> clientService.update(clientId, clientToUpdate))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Password must be at least 8 characters")
                .extracting("errorCode").isEqualTo("password_not_standard");

        verify(clientOperationsPort).findById(clientId);
        verify(clientOperationsPort).existsByClientIdExcludingId("password.update.test", clientId);
        verify(clientOperationsPort).existsByPersonIdentificationExcludingId("PASSWORD_UPDATE_ID", clientId);
        verify(clientOperationsPort, never()).save(any(Client.class));
    }

    @Test
    void shouldDeleteClientSuccessfully() {
        Long clientId = 1L;
        doNothing().when(clientOperationsPort).delete(clientId);

        clientService.delete(clientId);

        verify(clientOperationsPort).delete(clientId);
    }

    @Test
    void shouldAllowSameClientIdWhenUpdatingSameClient() {
        Long clientId = 1L;
        Client existingClient = createValidClient(clientId, "same.client", "SAME_ID");
        Client clientToUpdate = createValidClient(null, "same.client", "SAME_ID");

        when(clientOperationsPort.findById(clientId)).thenReturn(existingClient);
        when(clientOperationsPort.existsByClientIdExcludingId("same.client", clientId)).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentificationExcludingId("SAME_ID", clientId)).thenReturn(false);
        when(clientOperationsPort.save(any(Client.class))).thenReturn(existingClient);

        Client result = clientService.update(clientId, clientToUpdate);

        assertThat(result).isNotNull();
        assertThat(result.getClientId()).isEqualTo("same.client");

        verify(clientOperationsPort).findById(clientId);
        verify(clientOperationsPort).existsByClientIdExcludingId("same.client", clientId);
        verify(clientOperationsPort).existsByPersonIdentificationExcludingId("SAME_ID", clientId);
        verify(clientOperationsPort).save(any(Client.class));
    }


    @Test
    void shouldValidatePasswordMissingUppercase() {
        Client client = createValidClient(null, "test.client", "TEST_ID");
        client.setPassword("lowercase123@");

        when(clientOperationsPort.existsByClientId("test.client")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("TEST_ID")).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> clientService.create(client))
                .isInstanceOf(ApplicationException.class)
                .extracting("errorCode").isEqualTo("password_not_standard");
    }

    @Test
    void shouldValidatePasswordMissingDigit() {
        Client client = createValidClient(null, "test.client", "TEST_ID");
        client.setPassword("NoDigits@");

        when(clientOperationsPort.existsByClientId("test.client")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("TEST_ID")).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> clientService.create(client))
                .isInstanceOf(ApplicationException.class)
                .extracting("errorCode").isEqualTo("password_not_standard");
    }

    @Test
    void shouldValidatePasswordMissingSpecialChar() {
        Client client = createValidClient(null, "test.client", "TEST_ID");
        client.setPassword("NoSpecial123");

        when(clientOperationsPort.existsByClientId("test.client")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("TEST_ID")).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> clientService.create(client))
                .isInstanceOf(ApplicationException.class)
                .extracting("errorCode").isEqualTo("password_not_standard");
    }

    @Test
    void shouldValidatePasswordTooShort() {
        Client client = createValidClient(null, "test.client", "TEST_ID");
        client.setPassword("Short1@");

        when(clientOperationsPort.existsByClientId("test.client")).thenReturn(false);
        when(clientOperationsPort.existsByPersonIdentification("TEST_ID")).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> clientService.create(client))
                .isInstanceOf(ApplicationException.class)
                .extracting("errorCode").isEqualTo("password_not_standard");
    }

    private Client createValidClient(Long id, String clientId, String identification) {
        Person person = new Person();
        person.setName("Test Person");
        person.setGender("Male");
        person.setAge(30);
        person.setIdentification(identification);
        person.setAddress("Test Address");
        person.setPhone("555-0000");

        Client client = new Client();
        client.setId(id);
        client.setClientId(clientId);
        client.setPassword("ValidPass123@");
        client.setStatus(true);
        client.setPerson(person);

        return client;
    }


}
