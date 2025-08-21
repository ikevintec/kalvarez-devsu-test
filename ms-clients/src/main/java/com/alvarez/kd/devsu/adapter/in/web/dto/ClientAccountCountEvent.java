package com.alvarez.kd.devsu.adapter.in.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientAccountCountEvent {
    
    private Long clientId;
    private Integer activeAccountsCount;
    private LocalDateTime eventTimestamp;
    private String eventType;
}
