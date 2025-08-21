package com.alvarez.kd.devsu.application.service;

import com.alvarez.kd.devsu.application.port.in.ClientEventPort;
import com.alvarez.kd.devsu.application.port.in.ClientPort;
import com.alvarez.kd.devsu.application.port.out.ClientOperationsPort;
import com.alvarez.kd.devsu.common.UseCase;
import com.alvarez.kd.devsu.domain.Client;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.regex.Pattern;

import lombok.AllArgsConstructor;

@UseCase
@AllArgsConstructor
public class ClientService implements ClientPort, ClientEventPort {

    private final ClientOperationsPort clientOperationsPort;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<Client> findAll() {
        return clientOperationsPort.findAll();
    }

    @Override
    public Client findById(Long id) {
        Client client = clientOperationsPort.findById(id);
        if (client == null) {
            throw new ApplicationException(
                    "client_not_found",
                    String.format("Client with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }
        return client;
    }

    @Override
    public Client create(Client client) {
        validateClient(client);
        encryptPassword(client);
        return clientOperationsPort.save(client);
    }

    @Override
    public Client update(Long id, Client client) {
        Client existingClient = clientOperationsPort.findById(id);
        if (existingClient == null) {
            throw new ApplicationException(
                    "client_not_found",
                    String.format("Client with ID %s not found", id),
                    HttpStatus.NOT_FOUND
            );
        }

        client.setId(id);
        validateClientForUpdate(client, id);
        encryptPassword(client);
        return clientOperationsPort.save(client);
    }

    @Override
    public void delete(Long id) {
        clientOperationsPort.delete(id);
    }

    @Override
    public void updateActiveAccounts(Long clientId, Integer activeAccountsCount) {
        clientOperationsPort.updateActiveAccounts(clientId, activeAccountsCount);
    }

    private void validateClient(Client client) {
        if (clientOperationsPort.existsByClientId(client.getClientId())) {
            throw new ApplicationException(
                    "clientId_already_exists",
                    String.format("ClientId %s already exists", client.getClientId()),
                    HttpStatus.PRECONDITION_FAILED
            );
        }

        if (client.getPerson() != null && clientOperationsPort.existsByPersonIdentification(client.getPerson().getIdentification())) {
            throw new ApplicationException(
                    "identification_already_exists",
                    String.format("Identification %s already exists", client.getPerson().getIdentification()),
                    HttpStatus.PRECONDITION_FAILED
            );
        }

        validatePassword(client.getPassword());
    }

    private void validateClientForUpdate(Client client, Long excludeId) {
        if (clientOperationsPort.existsByClientIdExcludingId(client.getClientId(), excludeId)) {
            throw new ApplicationException(
                    "clientId_already_exists",
                    String.format("ClientId %s already exists", client.getClientId()),
                    HttpStatus.PRECONDITION_FAILED
            );
        }

        if (client.getPerson() != null && clientOperationsPort.existsByPersonIdentificationExcludingId(client.getPerson().getIdentification(), excludeId)) {
            throw new ApplicationException(
                    "identification_already_exists",
                    String.format("Identification %s already exists", client.getPerson().getIdentification()),
                    HttpStatus.PRECONDITION_FAILED
            );
        }

        validatePassword(client.getPassword());
    }

    private void validatePassword(String password) {
        String passwordRegex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$";
        Pattern pattern = Pattern.compile(passwordRegex);
        boolean isValidPassword = pattern.matcher(password).matches();
        if (!isValidPassword) {
            throw new ApplicationException(
                    "password_not_standard",
                    "Password must be at least 8 characters, including one uppercase letter, one digit, and one special character. No spaces allowed.",
                    HttpStatus.PRECONDITION_FAILED
            );
        }
    }

    private void encryptPassword(Client client) {
        if (client.getPassword() != null) {
            String encryptedPassword = passwordEncoder.encode(client.getPassword());
            client.setPassword(encryptedPassword);
        }
    }
}
