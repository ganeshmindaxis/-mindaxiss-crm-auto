package com.bizauto360.crm;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;
import com.bizauto360.crm.dto.CrmAnalyticsResponse;
import com.bizauto360.crm.dto.CustomerRequest;
import com.bizauto360.crm.dto.CustomerResponse;
import com.bizauto360.crm.dto.DealRequest;
import com.bizauto360.crm.dto.DealResponse;
import com.bizauto360.crm.dto.LeadRequest;
import com.bizauto360.crm.dto.LeadResponse;
import com.bizauto360.crm.dto.TaskRequest;
import com.bizauto360.crm.dto.TaskResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/crm")
public class CrmController {

    private final CrmService crmService;

    public CrmController(CrmService crmService) {
        this.crmService = crmService;
    }

    // ================= CUSTOMERS =================

    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> listCustomers() {
        return ResponseEntity.ok(ApiResponse.ok(crmService.listCustomers()));
    }

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(@PathVariable("customerId") Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(crmService.getCustomer(customerId)));
    }

    @PostMapping("/customers")
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = crmService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Customer created", response));
    }

    @PutMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable("customerId") Long customerId,
            @Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = crmService.updateCustomer(customerId, request);
        return ResponseEntity.ok(ApiResponse.ok("Customer updated", response));
    }

    @DeleteMapping("/customers/{customerId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable("customerId") Long customerId) {
        crmService.deleteCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Customer deleted", null));
    }

    // ================= LEADS =================

    @GetMapping("/leads")
    public ResponseEntity<ApiResponse<List<LeadResponse>>> listLeads() {
        return ResponseEntity.ok(ApiResponse.ok(crmService.listLeads()));
    }

    @GetMapping("/leads/{leadId}")
    public ResponseEntity<ApiResponse<LeadResponse>> getLead(@PathVariable("leadId") Long leadId) {
        return ResponseEntity.ok(ApiResponse.ok(crmService.getLead(leadId)));
    }

    @PostMapping("/leads")
    public ResponseEntity<ApiResponse<LeadResponse>> createLead(
            @Valid @RequestBody LeadRequest request) {
        LeadResponse response = crmService.createLead(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Lead created", response));
    }

    @PutMapping("/leads/{leadId}")
    public ResponseEntity<ApiResponse<LeadResponse>> updateLead(
            @PathVariable("leadId") Long leadId,
            @Valid @RequestBody LeadRequest request) {
        LeadResponse response = crmService.updateLead(leadId, request);
        return ResponseEntity.ok(ApiResponse.ok("Lead updated", response));
    }

    @DeleteMapping("/leads/{leadId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteLead(@PathVariable("leadId") Long leadId) {
        crmService.deleteLead(leadId);
        return ResponseEntity.ok(ApiResponse.ok("Lead deleted", null));
    }

    // ================= DEALS =================

    @GetMapping("/deals")
    public ResponseEntity<ApiResponse<List<DealResponse>>> listDeals() {
        return ResponseEntity.ok(ApiResponse.ok(crmService.listDeals()));
    }

    @PostMapping("/deals")
    public ResponseEntity<ApiResponse<DealResponse>> createDeal(
            @Valid @RequestBody DealRequest request) {
        DealResponse response = crmService.createDeal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Deal created", response));
    }

    // ================= TASKS =================

    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> listTasks() {
        return ResponseEntity.ok(ApiResponse.ok(crmService.listTasks()));
    }

    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request) {
        TaskResponse response = crmService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Task created", response));
    }

    @PatchMapping("/tasks/{taskId}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTaskStatus(
            @PathVariable("taskId") Long taskId,
            @RequestParam("status") String status) {
        TaskResponse response = crmService.updateTaskStatus(taskId, status);
        return ResponseEntity.ok(ApiResponse.ok("Task status updated", response));
    }

    // ================= ANALYTICS =================

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<CrmAnalyticsResponse>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.ok(crmService.getCrmAnalytics()));
    }
}
