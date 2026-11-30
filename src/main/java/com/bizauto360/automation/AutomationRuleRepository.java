package com.bizauto360.automation;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AutomationRuleRepository extends JpaRepository<AutomationRule, Long> {

    List<AutomationRule> findByTenant_Id(Long tenantId);

    List<AutomationRule> findByTenant_IdAndActiveTrue(Long tenantId);

    Optional<AutomationRule> findByIdAndTenant_Id(Long id, Long tenantId);

    List<AutomationRule> findByTenant_IdAndTriggerTypeAndActiveTrue(Long tenantId, String triggerType);
}
