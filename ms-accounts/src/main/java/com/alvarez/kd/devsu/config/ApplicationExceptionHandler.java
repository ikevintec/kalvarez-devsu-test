package com.alvarez.kd.devsu.config;

import com.alvarez.kd.devsu.domain.exceptions.ApiErrorResponse;
import com.alvarez.kd.devsu.domain.exceptions.ApplicationException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApplicationExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<?> handleApplicationException(
            final ApplicationException exception, final HttpServletRequest request
                                                       ) {
        var guid = UUID.randomUUID().toString();
        log.error(
                String.format("Error GUID=%s; error message: %s", guid, exception.getMessage()),
                exception
                 );
        var response = new ApiErrorResponse(
                exception.getErrorCode(),
                exception.getMessage()
        );
        return new ResponseEntity<>(response, exception.getHttpStatus());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolationException(
            final DataIntegrityViolationException exception, final HttpServletRequest request
                                                                  ) {
        var guid = UUID.randomUUID().toString();
        log.error(
                String.format("Error GUID=%s; database constraint violation: %s", guid, exception.getMessage()),
                exception
                 );
        
        String userFriendlyMessage = "Cannot perform this operation because it would violate data integrity constraints. " +
                                   "Please ensure all related records are handled properly before proceeding.";
        
        // Check for specific constraint types
        String rootCauseMessage = exception.getRootCause() != null ? 
                                exception.getRootCause().getMessage().toLowerCase() : "";
        
        if (rootCauseMessage.contains("foreign key") || rootCauseMessage.contains("constraint")) {
            if (rootCauseMessage.contains("clients") && rootCauseMessage.contains("person_id")) {
                userFriendlyMessage = "Cannot delete this person because they have associated clients. " +
                                    "Please delete the clients first before removing the person.";
            }
        }

        var response = new ApiErrorResponse(
                "data_integrity_violation",
                userFriendlyMessage
        );
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnknownException(
            final Exception exception, final HttpServletRequest request
                                                   ) {
        var guid = UUID.randomUUID().toString();
        log.error(
                String.format("Error GUID=%s; error message: %s", guid, exception.getMessage()),
                exception
                 );
        var response = new ApiErrorResponse(
                "unknown_error",
                exception.getMessage()
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
