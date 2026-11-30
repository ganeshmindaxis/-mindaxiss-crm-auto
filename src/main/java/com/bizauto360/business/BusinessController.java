package com.bizauto360.business;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.business.dto.BranchRequest;
import com.bizauto360.business.dto.BranchResponse;
import com.bizauto360.business.dto.BusinessResponse;
import com.bizauto360.business.dto.BusinessUpdateRequest;
import com.bizauto360.business.dto.DepartmentRequest;
import com.bizauto360.business.dto.DepartmentResponse;
import com.bizauto360.common.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/business")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    // Get current business profile
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<BusinessResponse>> getBusinessProfile() {
        BusinessResponse response = businessService.getBusinessProfile();
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // Update business profile (Owner/Admin only)
    @PatchMapping("/profile")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<BusinessResponse>> updateBusinessProfile(
            @Valid @RequestBody BusinessUpdateRequest request) {
        BusinessResponse response = businessService.updateBusinessProfile(request);
        return ResponseEntity.ok(ApiResponse.ok("Business profile updated successfully", response));
    }

    // List branches for current tenant
    @GetMapping("/branches")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> listBranches() {
        List<BranchResponse> branches = businessService.listBranches();
        return ResponseEntity.ok(ApiResponse.ok(branches));
    }

    // Create branch (Owner/Admin only)
    @PostMapping("/branches")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<BranchResponse>> createBranch(
            @Valid @RequestBody BranchRequest request) {
        BranchResponse response = businessService.createBranch(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Branch created successfully", response));
    }

    // List departments
    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> listDepartments() {
        List<DepartmentResponse> departments = businessService.listDepartments();
        return ResponseEntity.ok(ApiResponse.ok(departments));
    }

    // Create department (Owner/Admin only)
    @PostMapping("/departments")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        DepartmentResponse response = businessService.createDepartment(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Department created successfully", response));
    }
}
