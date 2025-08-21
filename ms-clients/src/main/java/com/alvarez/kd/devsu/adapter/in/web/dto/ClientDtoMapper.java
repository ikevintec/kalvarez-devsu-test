package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.domain.Client;

public class ClientDtoMapper {

    public static Client dtoToDomain(ClientRequest clientRequest) {
        return Client.builder()
                .clientId(clientRequest.getClientId())
                .password(clientRequest.getPassword())
                .status(clientRequest.getStatus())
                .activeAccounts(0)
                .person(PersonDtoMapper.dtoToDomain(clientRequest.getPerson()))
                .build();
    }

    public static ClientResponse domainToDto(Client client) {
        return ClientResponse.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .status(client.getStatus())
                .activeAccounts(client.getActiveAccounts())
                .person(PersonDtoMapper.domainToDto(client.getPerson()))
                .build();
    }
}
