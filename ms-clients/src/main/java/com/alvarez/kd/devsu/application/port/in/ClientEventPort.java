package com.alvarez.kd.devsu.application.port.in;

public interface ClientEventPort {
    void updateActiveAccounts(Long clientId, Integer activeAccountsCount);
}
