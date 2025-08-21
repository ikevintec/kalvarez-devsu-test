package com.alvarez.kd.devsu.application.port.out;

import com.alvarez.kd.devsu.domain.Account;

import java.util.List;

public interface AccountOperationsPort {
    List<Account> findAll();
    Account findById(Long id);
    List<Account> findByClientId(Long clientId);
    Account save(Account account);
    void delete(Long id);
    Boolean existsByAccountNumber(String accountNumber);
    Boolean existsByAccountNumberExcludingId(String accountNumber, Long excludeId);
    Boolean existsById(Long id);
}
