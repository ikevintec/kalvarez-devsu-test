package com.alvarez.kd.devsu.adapter.in.web;

import com.alvarez.kd.devsu.adapter.in.web.dto.TransactionDtoMapper;
import com.alvarez.kd.devsu.adapter.in.web.dto.TransactionRequest;
import com.alvarez.kd.devsu.adapter.in.web.dto.TransactionResponse;
import com.alvarez.kd.devsu.application.port.in.TransactionPort;
import com.alvarez.kd.devsu.common.WebAdapter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@WebAdapter
@RestController
@RequestMapping("v1/transactions")
@AllArgsConstructor
public class TransactionController {

    private final TransactionPort transactionPort;

    @GetMapping
    ResponseEntity<List<TransactionResponse>> findAll() {
        return ResponseEntity.ok().body(
                transactionPort.findAll().stream()
                        .map(TransactionDtoMapper::domainToDto)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    ResponseEntity<TransactionResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(
                TransactionDtoMapper.domainToDto(transactionPort.findById(id))
        );
    }

    @GetMapping("/account/{accountId}")
    ResponseEntity<List<TransactionResponse>> findByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok().body(
                transactionPort.findByAccountId(accountId).stream()
                        .map(TransactionDtoMapper::domainToDto)
                        .toList()
        );
    }

    @PostMapping
    ResponseEntity<TransactionResponse> save(@Valid @RequestBody TransactionRequest transactionRequest) {
        return new ResponseEntity<>(
                TransactionDtoMapper.domainToDto(transactionPort.create(TransactionDtoMapper.dtoToDomain(transactionRequest))),
                HttpStatus.CREATED
        );
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@Valid @PathVariable Long id) {
        transactionPort.delete(id);
        return ResponseEntity.noContent().build();
    }
}
