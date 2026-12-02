package com.bizauto360.call;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CallEventRepository extends JpaRepository<CallEvent, Long> {

    @Query("SELECT c FROM CallEvent c LEFT JOIN FETCH c.customer LEFT JOIN FETCH c.device WHERE c.tenant.id = :tenantId ORDER BY c.callTimestamp DESC")
    List<CallEvent> findByTenant_IdOrderByCallTimestampDesc(@Param("tenantId") Long tenantId);

    long countByTenant_Id(Long tenantId);

    long countByTenant_IdAndCallType(Long tenantId, String callType);

    boolean existsByTenant_IdAndPhoneNumberAndFollowupCreatedTrueAndCallTimestampAfter(
            Long tenantId, String phoneNumber, java.time.LocalDateTime timestamp);

    boolean existsByTenant_IdAndPhoneNumberAndFollowupCreatedTrueAndCallTimestampAfterAndIdNot(
            Long tenantId, String phoneNumber, java.time.LocalDateTime timestamp, Long id);
}
