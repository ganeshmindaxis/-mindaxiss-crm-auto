package com.bizauto360.tenant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;
import com.bizauto360.tenant.dto.TenantCreateRequest;
import com.bizauto360.tenant.dto.TenantOnboardRequest;
import com.bizauto360.tenant.dto.TenantOnboardResponse;
import com.bizauto360.tenant.dto.TenantResponse;
import com.bizauto360.tenant.dto.TenantUpdateRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    // Public Tenant Onboarding (Creates Tenant + Owner + Default Business Profile atomically)
    @PostMapping("/onboard")
    public ResponseEntity<ApiResponse<TenantOnboardResponse>> onboardTenant(
            @Valid @RequestBody TenantOnboardRequest request) {

        TenantOnboardResponse response = tenantService.onboardTenant(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tenant and owner account registered successfully", response));
    }

    // Legacy tenant registration
    @PostMapping
    public ResponseEntity<ApiResponse<TenantResponse>> registerTenant(
            @Valid @RequestBody TenantCreateRequest request) {

        TenantResponse response = tenantService.registerTenant(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tenant created successfully", response));
    }

    // Get current authenticated tenant profile
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<TenantResponse>> getCurrentTenant() {
        TenantResponse response = tenantService.getCurrentTenant();
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // Update current tenant profile (Owner/Admin only)
    @PatchMapping("/current")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<TenantResponse>> updateCurrentTenant(
            @Valid @RequestBody TenantUpdateRequest request) {

        TenantResponse response = tenantService.updateCurrentTenant(request);
        return ResponseEntity.ok(ApiResponse.ok("Tenant profile updated successfully", response));
    }
}
