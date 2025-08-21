package com.alvarez.kd.devsu.adapter.out.persistence;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.ClientEntity;
import com.alvarez.kd.devsu.adapter.out.persistence.entity.PersonEntity;
import com.alvarez.kd.devsu.adapter.out.persistence.mapper.ClientEntityMapper;
import com.alvarez.kd.devsu.adapter.out.persistence.repository.ClientRepository;
import com.alvarez.kd.devsu.application.port.out.ClientOperationsPort;
import com.alvarez.kd.devsu.common.PersistenceAdapter;
import com.alvarez.kd.devsu.domain.Client;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import lombok.AllArgsConstructor;

@PersistenceAdapter
@AllArgsConstructor
public class ClientPersistenceAdapter implements ClientOperationsPort {

    private final ClientRepository clientRepository;

    @Override
    public List<Client> findAll() {
        return clientRepository.findAll().stream()
                .map(ClientEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public Client findById(Long id) {
        return clientRepository.findById(id)
                .map(ClientEntityMapper::entityToDomain)
                .orElse(null);
    }

    @Override
    public Client save(Client client) {
        ClientEntity clientEntityToSave;
        
        if (client.getId() != null) {
            ClientEntity existingEntity = clientRepository.findById(client.getId()).orElse(null);
            if (existingEntity != null) {
                existingEntity.setClientId(client.getClientId());
                existingEntity.setPassword(client.getPassword());
                existingEntity.setStatus(client.getStatus());
                existingEntity.setActiveAccounts(client.getActiveAccounts() != null ? client.getActiveAccounts() : existingEntity.getActiveAccounts());
                
                if (client.getPerson() != null && existingEntity.getPerson() != null) {
                    PersonEntity existingPerson = existingEntity.getPerson();
                    existingPerson.setName(client.getPerson().getName());
                    existingPerson.setGender(client.getPerson().getGender());
                    existingPerson.setAge(client.getPerson().getAge());
                    existingPerson.setIdentification(client.getPerson().getIdentification());
                    existingPerson.setAddress(client.getPerson().getAddress());
                    existingPerson.setPhone(client.getPerson().getPhone());
                }
                
                clientEntityToSave = existingEntity;
            } else {
                clientEntityToSave = ClientEntityMapper.domainToEntity(client);
            }
        } else {
            clientEntityToSave = ClientEntityMapper.domainToEntity(client);
        }
        
        return ClientEntityMapper.entityToDomain(
                clientRepository.save(clientEntityToSave)
        );
    }

    @Override
    public void delete(Long id) {
        clientRepository.deleteById(id);
    }

    @Override
    public Boolean existsByClientId(String clientId) {
        return clientRepository.existsByClientId(clientId);
    }

    @Override
    public Boolean existsByPersonIdentification(String identification) {
        return clientRepository.existsByPersonIdentification(identification);
    }

    @Override
    public Boolean existsByClientIdExcludingId(String clientId, Long excludeId) {
        return clientRepository.existsByClientIdExcludingId(clientId, excludeId);
    }

    @Override
    public Boolean existsByPersonIdentificationExcludingId(String identification, Long excludeId) {
        return clientRepository.existsByPersonIdentificationExcludingId(identification, excludeId);
    }

    @Override
    @Transactional
    public void updateActiveAccounts(Long clientId, Integer activeAccountsCount) {
        clientRepository.updateActiveAccounts(clientId, activeAccountsCount);
    }
}
