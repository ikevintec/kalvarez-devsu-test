package com.alvarez.kd.devsu.domain.events;

public record AccountEvent(
        Long clientId,
        String eventType
) {}
