package com.alvarez.kd.devsu.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Client {

    private Long id;

    private String clientId;
    private String password;
    private Boolean status;
    private Integer activeAccounts;

    private Person person;
}
