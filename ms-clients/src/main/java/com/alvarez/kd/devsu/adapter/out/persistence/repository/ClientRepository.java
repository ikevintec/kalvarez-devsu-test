package com.alvarez.kd.devsu.adapter.out.persistence.repository;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.ClientEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<ClientEntity, Long> {
    Boolean existsByPersonId(Long personId);
    Boolean existsByClientId(String clientId);
    Boolean existsByPersonIdentification(String identification);
    
    @Query("""
            SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END 
            FROM ClientEntity c 
            WHERE c.clientId = :clientId AND c.id != :excludeId
            """)
    Boolean existsByClientIdExcludingId(@Param("clientId") String clientId, @Param("excludeId") Long excludeId);
    
    @Query("""
            SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END 
            FROM ClientEntity c 
            WHERE c.person.identification = :identification AND c.id != :excludeId
            """)
    Boolean existsByPersonIdentificationExcludingId(@Param("identification") String identification, @Param("excludeId") Long excludeId);

    @Modifying
    @Query("""
            UPDATE ClientEntity c 
            SET c.activeAccounts = :activeAccountsCount 
            WHERE c.id = :clientId
            """)
    void updateActiveAccounts(@Param("clientId") Long clientId, @Param("activeAccountsCount") Integer activeAccountsCount);
}
