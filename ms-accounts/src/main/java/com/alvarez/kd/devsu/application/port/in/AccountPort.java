package com.alvarez.kd.devsu.application.port.in;

import com.alvarez.kd.devsu.domain.Account;

import java.util.List;

public interface AccountPort {
    List<Account> findAll();
    Account findById(Long id);
    List<Account> findByClientId(Long clientId);
    Account create(Account account);
    Account update(Long id, Account account);
    void delete(Long id);
}
