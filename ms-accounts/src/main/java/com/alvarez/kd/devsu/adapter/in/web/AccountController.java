package com.alvarez.kd.devsu.adapter.in.web;

import com.alvarez.kd.devsu.adapter.in.web.dto.AccountCreateRequest;
import com.alvarez.kd.devsu.adapter.in.web.dto.AccountDtoMapper;
import com.alvarez.kd.devsu.adapter.in.web.dto.AccountResponse;
import com.alvarez.kd.devsu.adapter.in.web.dto.AccountUpdateRequest;
import com.alvarez.kd.devsu.application.port.in.AccountPort;
import com.alvarez.kd.devsu.common.WebAdapter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@WebAdapter
@RestController
@RequestMapping("v1/accounts")
@AllArgsConstructor
public class AccountController {

    private final AccountPort accountPort;



    @GetMapping
    ResponseEntity<List<AccountResponse>> findAll() {
        return ResponseEntity.ok().body(
                accountPort.findAll().stream()
                        .map(AccountDtoMapper::domainToDto)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    ResponseEntity<AccountResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(
                AccountDtoMapper.domainToDto(accountPort.findById(id))
        );
    }

    @GetMapping("/client/{clientId}")
    ResponseEntity<List<AccountResponse>> findByClientId(@PathVariable Long clientId) {
        return ResponseEntity.ok().body(
                accountPort.findByClientId(clientId).stream()
                        .map(AccountDtoMapper::domainToDto)
                        .toList()
        );
    }

    @PostMapping
    ResponseEntity<AccountResponse> save(@Valid @RequestBody AccountCreateRequest accountCreateRequest) {
        return new ResponseEntity<>(
                AccountDtoMapper.domainToDto(accountPort.create(AccountDtoMapper.createRequestToDomain(accountCreateRequest))),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    ResponseEntity<AccountResponse> update(@Valid @PathVariable Long id, @Valid @RequestBody AccountUpdateRequest accountUpdateRequest) {
        return ResponseEntity.ok(
                AccountDtoMapper.domainToDto(accountPort.update(id, AccountDtoMapper.updateRequestToDomain(accountUpdateRequest)))
        );
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@Valid @PathVariable Long id) {
        accountPort.delete(id);
        return ResponseEntity.noContent().build();
    }
}
