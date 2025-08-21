package com.alvarez.kd.devsu.application.port.out;

import com.alvarez.kd.devsu.domain.Client;

import java.util.List;

public interface ClientOperationsPort {
    List<Client> findAll();
    Client findById(Long id);
    Client save(Client client);
    void delete(Long id);
    Boolean existsByClientId(String clientId);
    Boolean existsByPersonIdentification(String identification);
    Boolean existsByClientIdExcludingId(String clientId, Long excludeId);
    Boolean existsByPersonIdentificationExcludingId(String identification, Long excludeId);
    void updateActiveAccounts(Long clientId, Integer activeAccountsCount);
}
