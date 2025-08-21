package com.alvarez.kd.devsu.application.port.in;

import com.alvarez.kd.devsu.domain.Client;

import java.util.List;

public interface ClientPort {
    List<Client> findAll();
    Client findById(Long id);
    Client create(Client client);
    Client update(Long id, Client client);
    void delete(Long id);
}
