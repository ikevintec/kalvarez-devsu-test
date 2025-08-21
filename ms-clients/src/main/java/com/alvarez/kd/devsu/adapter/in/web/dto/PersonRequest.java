package com.alvarez.kd.devsu.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PersonRequest {

    @NotNull(message = "The name field is required")
    private String name;

    @NotNull(message = "The gender field is required")
    private String gender;

    @NotNull(message = "The age field is required")
    private Integer age;

    @NotNull(message = "The identification field is required")
    private String identification;

    @NotNull(message = "The address field is required")
    private String address;

    @NotNull(message = "The phone field is required")
    private String phone;
}
