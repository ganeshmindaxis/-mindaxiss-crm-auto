package com.bizauto360.business;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.automation.AutoMessageConfig;
import com.bizauto360.automation.AutoMessageConfigRepository;
import com.bizauto360.common.response.ApiResponse;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@RestController
@RequestMapping("/api/v1/public")
public class PublicBusinessCardController {

    private final TenantRepository tenantRepository;
    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final AutoMessageConfigRepository autoMessageConfigRepository;

    public PublicBusinessCardController(
            TenantRepository tenantRepository,
            BusinessRepository businessRepository,
            BranchRepository branchRepository,
            AutoMessageConfigRepository autoMessageConfigRepository) {
        this.tenantRepository = tenantRepository;
        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
        this.autoMessageConfigRepository = autoMessageConfigRepository;
    }

    @GetMapping("/c/{slug}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDigitalCard(@PathVariable("slug") String slug) {
        Tenant tenant = tenantRepository.findBySlug(slug)
                .orElse(null);

        if (tenant == null) {
            return ResponseEntity.notFound().build();
        }

        Optional<Business> bizOpt = businessRepository.findByTenant_Id(tenant.getId());
        Optional<AutoMessageConfig> cfgOpt = autoMessageConfigRepository.findByTenant_Id(tenant.getId());

        Map<String, Object> card = new HashMap<>();
        card.put("businessName", tenant.getBusinessName());
        card.put("slug", tenant.getSlug());
        card.put("email", tenant.getEmail());
        card.put("phone", tenant.getPhone());
        card.put("businessType", tenant.getBusinessType());

        if (bizOpt.isPresent()) {
            Business b = bizOpt.get();
            card.put("legalName", b.getLegalName());
            card.put("gstin", b.getGstin());
            card.put("pan", b.getPan());
            card.put("website", b.getWebsite());
            card.put("logoUrl", b.getLogoUrl());
            card.put("industry", b.getIndustry());
            card.put("address", b.getAddressLine1());
            card.put("city", b.getCity());
            card.put("state", b.getState());
            card.put("pincode", b.getPincode());
        }

        if (cfgOpt.isPresent()) {
            AutoMessageConfig cfg = cfgOpt.get();
            card.put("googleReviewLink", cfg.getGoogleReviewLink());
            card.put("catalogPdfUrl", cfg.getCatalogPdfUrl());
            card.put("websiteUrl", cfg.getWebsiteUrl());
            card.put("workingHours", cfg.getBusinessHoursStart() + " - " + cfg.getBusinessHoursEnd());
            card.put("workingDays", cfg.getBusinessDays());
        } else {
            card.put("workingHours", "09:00 - 19:00");
            card.put("workingDays", "MON,TUE,WED,THU,FRI,SAT");
        }

        card.put("branches", branchRepository.findByTenant_Id(tenant.getId()));

        return ResponseEntity.ok(ApiResponse.success(card));
    }

    @GetMapping(value = "/download/companion-apk", produces = "application/vnd.android.package-archive")
    public ResponseEntity<org.springframework.core.io.Resource> downloadCompanionApk() {
        java.io.File file = new java.io.File("android-companion/bizauto-companion.apk");
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        org.springframework.core.io.FileSystemResource resource = new org.springframework.core.io.FileSystemResource(file);
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bizauto-companion.apk\"")
                .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, "application/vnd.android.package-archive")
                .contentLength(file.length())
                .body(resource);
    }
}
