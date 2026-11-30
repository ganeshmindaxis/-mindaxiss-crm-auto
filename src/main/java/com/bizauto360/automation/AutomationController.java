package com.bizauto360.automation;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/automation")
public class AutomationController {

    private final AutomationService automationService;

    public AutomationController(AutomationService automationService) {
        this.automationService = automationService;
    }

    @GetMapping("/rules")
    public ResponseEntity<ApiResponse<List<AutomationRule>>> listRules() {
        return ResponseEntity.ok(ApiResponse.ok(automationService.listRules()));
    }

    @PostMapping("/rules")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AutomationRule>> createRule(
            @Valid @RequestBody AutomationRuleRequest request) {
        AutomationRule rule = automationService.createRule(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Rule created", rule));
    }

    @PatchMapping("/rules/{ruleId}/toggle")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AutomationRule>> toggleRule(@PathVariable("ruleId") Long ruleId) {
        AutomationRule rule = automationService.toggleRule(ruleId);
        return ResponseEntity.ok(ApiResponse.ok("Rule status toggled", rule));
    }

    @DeleteMapping("/rules/{ruleId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRule(@PathVariable("ruleId") Long ruleId) {
        automationService.deleteRule(ruleId);
        return ResponseEntity.ok(ApiResponse.ok("Rule deleted", null));
    }

    @GetMapping("/executions")
    public ResponseEntity<ApiResponse<List<AutomationExecution>>> listExecutions() {
        return ResponseEntity.ok(ApiResponse.ok(automationService.listExecutions()));
    }
}
