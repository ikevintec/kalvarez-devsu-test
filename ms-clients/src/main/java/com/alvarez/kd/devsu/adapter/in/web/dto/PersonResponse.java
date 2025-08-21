package com.alvarez.kd.devsu.adapter.in.web.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PersonResponse {

    private Long id;
    private String name;
    private String gender;
    private Integer age;
    private String identification;
    private String address;
    private String phone;
}
