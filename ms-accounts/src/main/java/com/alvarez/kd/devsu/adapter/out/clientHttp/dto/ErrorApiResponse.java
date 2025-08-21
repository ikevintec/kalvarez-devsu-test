package com.alvarez.kd.devsu.adapter.out.clientHttp.dto;

import lombok.Data;

/**
 * DTO representing an error response from the external client microservice.
 */
@Data
public class ErrorApiResponse {
    private String errorCode;
    private String message;
}
