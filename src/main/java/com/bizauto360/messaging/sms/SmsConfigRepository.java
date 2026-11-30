package com.bizauto360.messaging.sms;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmsConfigRepository extends JpaRepository<SmsConfig, Long> {

    Optional<SmsConfig> findByTenant_Id(Long tenantId);
}
