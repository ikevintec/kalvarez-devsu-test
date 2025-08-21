package com.alvarez.kd.devsu.adapter.out.persistence.mapper;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.ClientEntity;
import com.alvarez.kd.devsu.domain.Client;

public class ClientEntityMapper {

    public static Client entityToDomain(ClientEntity clientEntity) {
        return Client.builder()
                .id(clientEntity.getId())
                .clientId(clientEntity.getClientId())
                .password(clientEntity.getPassword())
                .status(clientEntity.getStatus())
                .activeAccounts(clientEntity.getActiveAccounts())
                .person(PersonEntityMapper.entityToDomain(clientEntity.getPerson()))
                .build();
    }

    public static ClientEntity domainToEntity(Client client) {
        return ClientEntity.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .password(client.getPassword())
                .status(client.getStatus())
                .activeAccounts(client.getActiveAccounts() != null ? client.getActiveAccounts() : 0)
                .person(PersonEntityMapper.domainToEntity(client.getPerson()))
                .build();
    }
}
