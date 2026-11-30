package com.bizauto360.automation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AutomationExecutionRepository extends JpaRepository<AutomationExecution, Long> {

    List<AutomationExecution> findByTenant_IdOrderByExecutedAtDesc(Long tenantId);
}
