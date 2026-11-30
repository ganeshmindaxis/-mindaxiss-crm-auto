package com.bizauto360.automation;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AutoMessageConfigRepository extends JpaRepository<AutoMessageConfig, Long> {

    Optional<AutoMessageConfig> findByTenant_Id(Long tenantId);
}
