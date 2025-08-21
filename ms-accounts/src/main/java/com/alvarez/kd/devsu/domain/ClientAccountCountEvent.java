package com.alvarez.kd.devsu.domain;

import java.time.LocalDateTime;

public record ClientAccountCountEvent(
        Long clientId,
        Integer activeAccountsCount,
        LocalDateTime eventTimestamp,
        String eventType
) {}
