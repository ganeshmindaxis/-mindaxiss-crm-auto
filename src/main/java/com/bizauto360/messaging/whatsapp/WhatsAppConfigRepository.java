package com.bizauto360.messaging.whatsapp;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WhatsAppConfigRepository extends JpaRepository<WhatsAppConfig, Long> {

    Optional<WhatsAppConfig> findByTenant_Id(Long tenantId);
}
