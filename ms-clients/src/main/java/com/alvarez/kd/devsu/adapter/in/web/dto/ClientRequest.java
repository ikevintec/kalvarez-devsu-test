package com.alvarez.kd.devsu.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClientRequest {

    @NotNull(message = "The clientId field is required")
    private String clientId;

    @NotNull(message = "The password field is required")
    private String password;

    @NotNull(message = "The status field is required")
    private Boolean status;

    @NotNull(message = "The person field is required")
    private PersonRequest person;
}
