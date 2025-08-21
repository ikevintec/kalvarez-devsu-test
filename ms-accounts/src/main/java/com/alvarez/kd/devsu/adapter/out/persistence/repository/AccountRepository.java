package com.alvarez.kd.devsu.adapter.out.persistence.repository;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.AccountEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    
    List<AccountEntity> findByClientId(Long clientId);
    
    Boolean existsByAccountNumber(String accountNumber);
    
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM AccountEntity a WHERE a.accountNumber = :accountNumber AND a.id != :excludeId")
    Boolean existsByAccountNumberExcludingId(@Param("accountNumber") String accountNumber, @Param("excludeId") Long excludeId);
}
