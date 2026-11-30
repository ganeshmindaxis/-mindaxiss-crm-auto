package com.bizauto360.crm;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DealRepository extends JpaRepository<Deal, Long> {

    List<Deal> findByTenant_Id(Long tenantId);

    Optional<Deal> findByIdAndTenant_Id(Long id, Long tenantId);

    long countByTenant_Id(Long tenantId);
}
