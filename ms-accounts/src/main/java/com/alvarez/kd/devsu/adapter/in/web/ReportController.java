package com.alvarez.kd.devsu.adapter.in.web;

import com.alvarez.kd.devsu.adapter.in.web.dto.AccountStatementDtoMapper;
import com.alvarez.kd.devsu.adapter.in.web.dto.AccountStatementResponse;
import com.alvarez.kd.devsu.application.port.in.ReportPort;
import com.alvarez.kd.devsu.application.port.out.ClientValidationPort;
import com.alvarez.kd.devsu.common.WebAdapter;
import com.alvarez.kd.devsu.domain.AccountStatement;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@WebAdapter
@RestController
@RequestMapping("v1/reports")
@Tag(name = "Reports", description = "Financial reports generation API")
@Validated
@AllArgsConstructor
public class ReportController {

    private final ReportPort reportPort;
    private final ClientValidationPort clientValidationPort;

    @Operation(summary = "Generate account statement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @GetMapping("/account-statement")
    public ResponseEntity<AccountStatementResponse> generateAccountStatement(
            @RequestParam Long clientId,
            @RequestParam @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$") String startDate,
            @RequestParam @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$") String endDate) {
        
        AccountStatement statement = reportPort.generateAccountStatement(clientId, startDate, endDate);
        
        ClientValidationPort.ClientInfo clientInfo = null;
        try {
            clientInfo = clientValidationPort.getClientInfo(clientId);
        } catch (Exception e) {
            log.warn("Could not retrieve client info for client {}: {}", clientId, e.getMessage());
        }
        
        AccountStatementResponse response = AccountStatementDtoMapper.domainToDto(statement, clientInfo);
        return ResponseEntity.ok(response);
    }
}
