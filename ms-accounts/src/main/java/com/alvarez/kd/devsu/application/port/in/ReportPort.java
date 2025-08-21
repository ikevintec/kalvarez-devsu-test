package com.alvarez.kd.devsu.application.port.in;

import com.alvarez.kd.devsu.domain.AccountStatement;

public interface ReportPort {
    AccountStatement generateAccountStatement(Long clientId, String startDate, String endDate);
}
