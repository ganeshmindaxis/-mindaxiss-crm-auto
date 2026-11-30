package com.bizauto360.notification;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByTenant_IdOrderByCreatedAtDesc(Long tenantId);

    long countByTenant_IdAndReadStatusFalse(Long tenantId);
}
