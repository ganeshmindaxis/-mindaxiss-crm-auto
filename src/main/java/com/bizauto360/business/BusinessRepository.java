package com.bizauto360.business;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {

    Optional<Business> findByTenant_Id(Long tenantId);

    boolean existsByTenant_Id(Long tenantId);
}
