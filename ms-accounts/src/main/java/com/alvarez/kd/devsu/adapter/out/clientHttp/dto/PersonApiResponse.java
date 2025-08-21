package com.alvarez.kd.devsu.adapter.out.clientHttp.dto;

import lombok.Data;

/**
 * DTO representing a person response from the external client microservice.
 */
@Data
public class PersonApiResponse {
    private Long id;
    private String name;
    private String gender;
    private Integer age;
    private String identification;
    private String address;
    private String phone;
}
