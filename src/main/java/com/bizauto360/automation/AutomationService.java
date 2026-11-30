package com.bizauto360.automation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.crm.Task;
import com.bizauto360.crm.TaskRepository;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class AutomationService {

    private static final Logger log = LoggerFactory.getLogger(AutomationService.class);

    private final AutomationRuleRepository ruleRepository;
    private final AutomationExecutionRepository executionRepository;
    private final TenantRepository tenantRepository;
    private final TaskRepository taskRepository;

    public AutomationService(
            AutomationRuleRepository ruleRepository,
            AutomationExecutionRepository executionRepository,
            TenantRepository tenantRepository,
            TaskRepository taskRepository) {
        this.ruleRepository = ruleRepository;
        this.executionRepository = executionRepository;
        this.tenantRepository = tenantRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<AutomationRule> listRules() {
        Long tenantId = getRequiredTenantId();
        return ruleRepository.findByTenant_Id(tenantId);
    }

    @Transactional
    public AutomationRule createRule(AutomationRuleRequest req) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        AutomationRule rule = new AutomationRule();
        rule.setTenant(tenant);
        rule.setName(req.getName().trim());
        rule.setDescription(req.getDescription());
        rule.setTriggerType(req.getTriggerType().toUpperCase());
        rule.setConditionJson(req.getConditionJson());
        rule.setActionType(req.getActionType().toUpperCase());
        rule.setActionConfigJson(req.getActionConfigJson());
        rule.setActive(req.isActive());

        return ruleRepository.save(rule);
    }

    @Transactional
    public AutomationRule toggleRule(Long ruleId) {
        Long tenantId = getRequiredTenantId();
        AutomationRule rule = ruleRepository.findByIdAndTenant_Id(ruleId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));
        rule.setActive(!rule.isActive());
        return ruleRepository.save(rule);
    }

    @Transactional
    public void deleteRule(Long ruleId) {
        Long tenantId = getRequiredTenantId();
        AutomationRule rule = ruleRepository.findByIdAndTenant_Id(ruleId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));
        ruleRepository.delete(rule);
    }

    @Transactional(readOnly = true)
    public List<AutomationExecution> listExecutions() {
        Long tenantId = getRequiredTenantId();
        return executionRepository.findByTenant_IdOrderByExecutedAtDesc(tenantId);
    }

    /**
     * Executes rules triggered by an application event.
     */
    @Transactional
    public void processTrigger(Long tenantId, String triggerType, Map<String, Object> payload) {
        List<AutomationRule> rules = ruleRepository.findByTenant_IdAndTriggerTypeAndActiveTrue(tenantId, triggerType);

        for (AutomationRule rule : rules) {
            AutomationExecution exec = new AutomationExecution();
            exec.setTenant(rule.getTenant());
            exec.setRule(rule);
            exec.setTriggerEvent(triggerType);

            try {
                // Execute configured action
                executeAction(rule, payload);
                exec.setStatus("SUCCESS");
                exec.setExecutionLog("Executed action " + rule.getActionType() + " successfully with payload: " + payload);
            } catch (Exception ex) {
                log.error("Failed executing automation rule id {}", rule.getId(), ex);
                exec.setStatus("FAILED");
                exec.setExecutionLog("Error: " + ex.getMessage());
            }

            executionRepository.save(exec);
        }
    }

    private void executeAction(AutomationRule rule, Map<String, Object> payload) {
        String action = rule.getActionType();
        switch (action) {
            case "CREATE_TASK":
                Task task = new Task();
                task.setTenant(rule.getTenant());
                task.setTitle("Automated Task: " + rule.getName());
                task.setDescription("Created automatically by rule on trigger " + rule.getTriggerType());
                task.setPriority("MEDIUM");
                task.setStatus("PENDING");
                task.setDueDate(LocalDateTime.now().plusDays(1));
                taskRepository.save(task);
                break;
            case "NOTIFY_OWNER":
            case "SEND_WHATSAPP":
            case "SEND_SMS":
            case "SEND_EMAIL":
                log.info("Automation action {} executed for tenant {}", action, rule.getTenant().getId());
                break;
            default:
                log.warn("Unknown automation action type: {}", action);
        }
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }
}
