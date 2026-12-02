package com.bizauto360.tenant;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.auth.JwtService;
import com.bizauto360.auth.RefreshToken;
import com.bizauto360.auth.RefreshTokenRepository;
import com.bizauto360.automation.AutoMessageConfig;
import com.bizauto360.automation.AutoMessageConfigRepository;
import com.bizauto360.business.Branch;
import com.bizauto360.business.BranchRepository;
import com.bizauto360.business.Business;
import com.bizauto360.business.BusinessRepository;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.DuplicateResourceException;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.device.Device;
import com.bizauto360.device.DeviceRepository;
import com.bizauto360.tenant.dto.TenantCreateRequest;
import com.bizauto360.tenant.dto.TenantOnboardRequest;
import com.bizauto360.tenant.dto.TenantOnboardResponse;
import com.bizauto360.tenant.dto.TenantResponse;
import com.bizauto360.tenant.dto.TenantUpdateRequest;
import com.bizauto360.user.User;
import com.bizauto360.user.UserRepository;
import com.bizauto360.user.UserRole;
import com.bizauto360.user.UserStatus;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final DeviceRepository deviceRepository;
    private final AutoMessageConfigRepository autoMessageConfigRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public TenantService(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            BusinessRepository businessRepository,
            BranchRepository branchRepository,
            RefreshTokenRepository refreshTokenRepository,
            DeviceRepository deviceRepository,
            AutoMessageConfigRepository autoMessageConfigRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.deviceRepository = deviceRepository;
        this.autoMessageConfigRepository = autoMessageConfigRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public TenantResponse registerTenant(TenantCreateRequest request) {
        String slug = request.getSlug().trim().toLowerCase();

        if (tenantRepository.existsBySlug(slug)) {
            throw new DuplicateResourceException("Business slug already exists: " + slug);
        }

        Tenant tenant = new Tenant();
        tenant.setBusinessName(request.getBusinessName().trim());
        tenant.setSlug(slug);
        tenant.setEmail(request.getEmail());
        tenant.setPhone(request.getPhone());
        tenant.setBusinessType(request.getBusinessType());
        tenant.setStatus(TenantStatus.ACTIVE);

        Tenant savedTenant = tenantRepository.save(tenant);
        return mapToResponse(savedTenant);
    }

    @Transactional
    public TenantOnboardResponse onboardTenant(TenantOnboardRequest request) {
        String slug = request.getSlug().trim().toLowerCase();

        if (tenantRepository.existsBySlug(slug)) {
            throw new DuplicateResourceException("Business slug already exists: " + slug);
        }

        // 1. Create Tenant
        Tenant tenant = new Tenant();
        tenant.setBusinessName(request.getBusinessName().trim());
        tenant.setSlug(slug);
        tenant.setEmail(request.getBusinessEmail());
        tenant.setPhone(request.getBusinessPhone());
        tenant.setBusinessType(request.getBusinessType());
        tenant.setStatus(TenantStatus.ACTIVE);
        Tenant savedTenant = tenantRepository.save(tenant);

        // 2. Create Business profile
        Business business = new Business();
        business.setTenant(savedTenant);
        business.setCompanyName(request.getBusinessName().trim());
        business.setIndustry(request.getIndustry());
        business.setBusinessType(request.getBusinessType());
        business.setBusinessEmail(request.getBusinessEmail());
        business.setBusinessPhone(request.getBusinessPhone());
        business.setAddressLine1(request.getAddressLine1());
        business.setCity(request.getCity());
        business.setState(request.getState());
        business.setPincode(request.getPincode());
        businessRepository.save(business);

        // 3. Create Default Headquarters Branch
        Branch branch = new Branch();
        branch.setTenant(savedTenant);
        branch.setName("Headquarters");
        branch.setCode("HQ");
        branch.setPhone(request.getBusinessPhone());
        branch.setEmail(request.getBusinessEmail());
        branch.setAddress(request.getAddressLine1());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());
        branch.setHeadquarters(true);
        branch.setStatus("ACTIVE");
        branchRepository.save(branch);

        // 4. Create Owner User
        String ownerEmail = request.getEmail().trim().toLowerCase();
        User owner = new User();
        owner.setTenant(savedTenant);
        owner.setFirstName(request.getFirstName().trim());
        owner.setLastName(request.getLastName() != null ? request.getLastName().trim() : null);
        owner.setEmail(ownerEmail);
        owner.setPhone(request.getPhone());
        owner.setPassword(passwordEncoder.encode(request.getPassword()));
        owner.setRole(UserRole.OWNER);
        owner.setStatus(UserStatus.ACTIVE);
        User savedOwner = userRepository.save(owner);

        // 4b. Provision default Telephony Device & Auto-Message Config for this new tenant
        Device defaultDevice = new Device();
        defaultDevice.setTenant(savedTenant);
        defaultDevice.setDeviceIdentifier("dev_" + UUID.randomUUID().toString().substring(0, 8));
        defaultDevice.setDeviceName("Primary Business Handset");
        defaultDevice.setDeviceModel("Android Companion");
        defaultDevice.setPhoneNumber(request.getBusinessPhone() != null ? request.getBusinessPhone() : request.getPhone());
        defaultDevice.setAndroidVersion("Android 14");
        defaultDevice.setAppVersion("1.1.0");
        defaultDevice.setApiKey("dev_" + UUID.randomUUID().toString().replace("-", ""));
        defaultDevice.setStatus("ACTIVE");
        defaultDevice.setAssignedUser(savedOwner);
        deviceRepository.save(defaultDevice);

        AutoMessageConfig defaultAutoMsg = new AutoMessageConfig();
        defaultAutoMsg.setTenant(savedTenant);
        defaultAutoMsg.setEnabled(true);
        defaultAutoMsg.setIncomingEnabled(true);
        defaultAutoMsg.setOutgoingEnabled(false);
        defaultAutoMsg.setMissedEnabled(true);
        defaultAutoMsg.setPreferredChannel("WHATSAPP");
        autoMessageConfigRepository.save(defaultAutoMsg);

        // 5. Generate Access & Refresh Tokens
        String accessToken = jwtService.generateToken(savedOwner);
        String refreshTokenStr = jwtService.generateRefreshToken(savedOwner);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(savedOwner);
        refreshToken.setTenant(savedTenant);
        refreshToken.setToken(refreshTokenStr);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(refreshToken);

        // 6. Build Onboard Response
        TenantOnboardResponse response = new TenantOnboardResponse();
        response.setTenantId(savedTenant.getId());
        response.setBusinessName(savedTenant.getBusinessName());
        response.setSlug(savedTenant.getSlug());
        response.setOwnerId(savedOwner.getId());
        response.setOwnerEmail(savedOwner.getEmail());
        response.setOwnerName(savedOwner.getFirstName() + (savedOwner.getLastName() != null ? " " + savedOwner.getLastName() : ""));
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshTokenStr);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpiration());

        return response;
    }

    @Transactional(readOnly = true)
    public TenantResponse getCurrentTenant() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResourceNotFoundException("No tenant context found");
        }
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        return mapToResponse(tenant);
    }

    @Transactional
    public TenantResponse updateCurrentTenant(TenantUpdateRequest request) {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResourceNotFoundException("No tenant context found");
        }
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        if (request.getBusinessName() != null && !request.getBusinessName().isBlank()) {
            tenant.setBusinessName(request.getBusinessName().trim());
        }
        if (request.getEmail() != null) {
            tenant.setEmail(request.getEmail().trim());
        }
        if (request.getPhone() != null) {
            tenant.setPhone(request.getPhone().trim());
        }
        if (request.getBusinessType() != null) {
            tenant.setBusinessType(request.getBusinessType().trim());
        }

        Tenant updated = tenantRepository.save(tenant);
        return mapToResponse(updated);
    }

    private TenantResponse mapToResponse(Tenant tenant) {
        TenantResponse response = new TenantResponse();
        response.setId(tenant.getId());
        response.setBusinessName(tenant.getBusinessName());
        response.setSlug(tenant.getSlug());
        response.setEmail(tenant.getEmail());
        response.setPhone(tenant.getPhone());
        response.setBusinessType(tenant.getBusinessType());
        response.setStatus(tenant.getStatus());
        response.setCreatedAt(tenant.getCreatedAt());
        return response;
    }
}
