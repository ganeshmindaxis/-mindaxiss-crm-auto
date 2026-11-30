package com.bizauto360.business;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.business.dto.BranchRequest;
import com.bizauto360.business.dto.BranchResponse;
import com.bizauto360.business.dto.BusinessResponse;
import com.bizauto360.business.dto.BusinessUpdateRequest;
import com.bizauto360.business.dto.DepartmentRequest;
import com.bizauto360.business.dto.DepartmentResponse;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final DepartmentRepository departmentRepository;
    private final TenantRepository tenantRepository;

    public BusinessService(
            BusinessRepository businessRepository,
            BranchRepository branchRepository,
            DepartmentRepository departmentRepository,
            TenantRepository tenantRepository) {
        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
        this.departmentRepository = departmentRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public BusinessResponse getBusinessProfile() {
        Long tenantId = getRequiredTenantId();
        Business business = businessRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultBusiness(tenantId));
        return mapToResponse(business);
    }

    @Transactional
    public BusinessResponse updateBusinessProfile(BusinessUpdateRequest request) {
        Long tenantId = getRequiredTenantId();
        Business business = businessRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultBusiness(tenantId));

        if (request.getCompanyName() != null) business.setCompanyName(request.getCompanyName().trim());
        if (request.getLegalName() != null) business.setLegalName(request.getLegalName().trim());
        if (request.getGstin() != null) business.setGstin(request.getGstin().trim());
        if (request.getPan() != null) business.setPan(request.getPan().trim());
        if (request.getWebsite() != null) business.setWebsite(request.getWebsite().trim());
        if (request.getLogoUrl() != null) business.setLogoUrl(request.getLogoUrl().trim());
        if (request.getIndustry() != null) business.setIndustry(request.getIndustry().trim());
        if (request.getBusinessType() != null) business.setBusinessType(request.getBusinessType().trim());
        if (request.getBusinessEmail() != null) business.setBusinessEmail(request.getBusinessEmail().trim());
        if (request.getBusinessPhone() != null) business.setBusinessPhone(request.getBusinessPhone().trim());
        if (request.getAddressLine1() != null) business.setAddressLine1(request.getAddressLine1().trim());
        if (request.getAddressLine2() != null) business.setAddressLine2(request.getAddressLine2().trim());
        if (request.getCity() != null) business.setCity(request.getCity().trim());
        if (request.getState() != null) business.setState(request.getState().trim());
        if (request.getPincode() != null) business.setPincode(request.getPincode().trim());
        if (request.getTimezone() != null) business.setTimezone(request.getTimezone().trim());

        Business saved = businessRepository.save(business);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> listBranches() {
        Long tenantId = getRequiredTenantId();
        return branchRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapBranchToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BranchResponse createBranch(BranchRequest request) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Branch branch = new Branch();
        branch.setTenant(tenant);
        branch.setName(request.getName().trim());
        branch.setCode(request.getCode());
        branch.setPhone(request.getPhone());
        branch.setEmail(request.getEmail());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());
        branch.setHeadquarters(request.isHeadquarters());
        branch.setStatus("ACTIVE");

        Branch saved = branchRepository.save(branch);
        return mapBranchToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments() {
        Long tenantId = getRequiredTenantId();
        return departmentRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapDepartmentToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Department department = new Department();
        department.setTenant(tenant);
        department.setName(request.getName().trim());
        department.setDescription(request.getDescription());

        Department saved = departmentRepository.save(department);
        return mapDepartmentToResponse(saved);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }

    private Business createDefaultBusiness(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Business business = new Business();
        business.setTenant(tenant);
        business.setCompanyName(tenant.getBusinessName());
        business.setBusinessType(tenant.getBusinessType());
        business.setBusinessEmail(tenant.getEmail());
        business.setBusinessPhone(tenant.getPhone());
        return businessRepository.save(business);
    }

    private BusinessResponse mapToResponse(Business b) {
        BusinessResponse resp = new BusinessResponse();
        resp.setId(b.getId());
        resp.setTenantId(b.getTenant().getId());
        resp.setCompanyName(b.getCompanyName());
        resp.setLegalName(b.getLegalName());
        resp.setGstin(b.getGstin());
        resp.setPan(b.getPan());
        resp.setWebsite(b.getWebsite());
        resp.setLogoUrl(b.getLogoUrl());
        resp.setIndustry(b.getIndustry());
        resp.setBusinessType(b.getBusinessType());
        resp.setBusinessEmail(b.getBusinessEmail());
        resp.setBusinessPhone(b.getBusinessPhone());
        resp.setAddressLine1(b.getAddressLine1());
        resp.setAddressLine2(b.getAddressLine2());
        resp.setCity(b.getCity());
        resp.setState(b.getState());
        resp.setPincode(b.getPincode());
        resp.setCountry(b.getCountry());
        resp.setTimezone(b.getTimezone());
        resp.setCreatedAt(b.getCreatedAt());
        resp.setUpdatedAt(b.getUpdatedAt());
        return resp;
    }

    private BranchResponse mapBranchToResponse(Branch br) {
        BranchResponse resp = new BranchResponse();
        resp.setId(br.getId());
        resp.setTenantId(br.getTenant().getId());
        resp.setName(br.getName());
        resp.setCode(br.getCode());
        resp.setPhone(br.getPhone());
        resp.setEmail(br.getEmail());
        resp.setAddress(br.getAddress());
        resp.setCity(br.getCity());
        resp.setState(br.getState());
        resp.setPincode(br.getPincode());
        resp.setHeadquarters(br.isHeadquarters());
        resp.setStatus(br.getStatus());
        resp.setCreatedAt(br.getCreatedAt());
        return resp;
    }

    private DepartmentResponse mapDepartmentToResponse(Department d) {
        DepartmentResponse resp = new DepartmentResponse();
        resp.setId(d.getId());
        resp.setTenantId(d.getTenant().getId());
        resp.setName(d.getName());
        resp.setDescription(d.getDescription());
        resp.setCreatedAt(d.getCreatedAt());
        return resp;
    }
}
