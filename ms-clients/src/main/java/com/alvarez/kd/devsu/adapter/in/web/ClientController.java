package com.alvarez.kd.devsu.adapter.in.web;

import com.alvarez.kd.devsu.adapter.in.web.dto.ClientDtoMapper;
import com.alvarez.kd.devsu.adapter.in.web.dto.ClientRequest;
import com.alvarez.kd.devsu.adapter.in.web.dto.ClientResponse;
import com.alvarez.kd.devsu.application.port.in.ClientPort;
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
@RequestMapping("v1/clients")
@AllArgsConstructor
public class ClientController {

    private final ClientPort clientPort;

    @GetMapping
    ResponseEntity<List<ClientResponse>> findAll() {
        return ResponseEntity.ok().body(
                clientPort.findAll().stream()
                        .map(ClientDtoMapper::domainToDto)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    ResponseEntity<ClientResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ClientDtoMapper.domainToDto(clientPort.findById(id))
        );
    }

    @PostMapping
    ResponseEntity<ClientResponse> save(@Valid @RequestBody ClientRequest clientRequest) {
        return new ResponseEntity<>(
                ClientDtoMapper.domainToDto(clientPort.create(ClientDtoMapper.dtoToDomain(clientRequest))),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    ResponseEntity<ClientResponse> update(@Valid @PathVariable Long id, @Valid @RequestBody ClientRequest clientRequest) {
        return ResponseEntity.ok(
                ClientDtoMapper.domainToDto(clientPort.update(id, ClientDtoMapper.dtoToDomain(clientRequest)))
        );
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@Valid @PathVariable Long id) {
        clientPort.delete(id);
        return ResponseEntity.noContent().build();
    }
}
