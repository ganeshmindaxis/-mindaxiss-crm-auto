package com.bizauto360.crm;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {

    List<Lead> findByTenant_Id(Long tenantId);

    Page<Lead> findByTenant_Id(Long tenantId, Pageable pageable);

    Optional<Lead> findByIdAndTenant_Id(Long id, Long tenantId);

    long countByTenant_Id(Long tenantId);

    long countByTenant_IdAndStatus(Long tenantId, String status);
}
