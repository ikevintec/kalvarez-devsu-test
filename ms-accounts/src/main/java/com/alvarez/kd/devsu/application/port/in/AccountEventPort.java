package com.alvarez.kd.devsu.application.port.in;

public interface AccountEventPort {
    void handleAccountEvent(Long clientId, String eventType);
}
