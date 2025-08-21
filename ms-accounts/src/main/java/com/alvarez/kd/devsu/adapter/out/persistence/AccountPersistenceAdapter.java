package com.alvarez.kd.devsu.adapter.out.persistence;

import com.alvarez.kd.devsu.adapter.out.persistence.mapper.AccountEntityMapper;
import com.alvarez.kd.devsu.adapter.out.persistence.repository.AccountRepository;
import com.alvarez.kd.devsu.application.port.out.AccountOperationsPort;
import com.alvarez.kd.devsu.common.PersistenceAdapter;
import com.alvarez.kd.devsu.domain.Account;

import java.util.List;

import lombok.AllArgsConstructor;

@PersistenceAdapter
@AllArgsConstructor
public class AccountPersistenceAdapter implements AccountOperationsPort {

    private final AccountRepository accountRepository;

    @Override
    public List<Account> findAll() {
        return accountRepository.findAll().stream()
                .map(AccountEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public Account findById(Long id) {
        return accountRepository.findById(id)
                .map(AccountEntityMapper::entityToDomain)
                .orElse(null);
    }

    @Override
    public List<Account> findByClientId(Long clientId) {
        return accountRepository.findByClientId(clientId).stream()
                .map(AccountEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public Account save(Account account) {
        return AccountEntityMapper.entityToDomain(
                accountRepository.save(AccountEntityMapper.domainToEntity(account))
        );
    }

    @Override
    public void delete(Long id) {
        accountRepository.deleteById(id);
    }

    @Override
    public Boolean existsByAccountNumber(String accountNumber) {
        return accountRepository.existsByAccountNumber(accountNumber);
    }

    @Override
    public Boolean existsByAccountNumberExcludingId(String accountNumber, Long excludeId) {
        return accountRepository.existsByAccountNumberExcludingId(accountNumber, excludeId);
    }

    @Override
    public Boolean existsById(Long id) {
        return accountRepository.existsById(id);
    }
}
