package com.bizauto360.webhook;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WebhookRepository extends JpaRepository<Webhook, Long> {

    List<Webhook> findByTenant_Id(Long tenantId);

    Optional<Webhook> findByIdAndTenant_Id(Long id, Long tenantId);
}
