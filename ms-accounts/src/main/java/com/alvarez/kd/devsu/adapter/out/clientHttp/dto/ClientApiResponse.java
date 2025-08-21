package com.alvarez.kd.devsu.adapter.out.clientHttp.dto;

import lombok.Data;

/**
 * DTO representing a client response from the external client microservice.
 */
@Data
public class ClientApiResponse {
    private Long id;
    private String clientId;
    private Boolean status;
    private PersonApiResponse person;
}
