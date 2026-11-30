package com.bizauto360.messaging.sms;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmsMessageRepository extends JpaRepository<SmsMessage, Long> {

    List<SmsMessage> findByTenant_IdOrderByCreatedAtDesc(Long tenantId);
}
