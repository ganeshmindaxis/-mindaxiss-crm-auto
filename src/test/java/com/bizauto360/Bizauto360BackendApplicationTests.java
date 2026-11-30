package com.bizauto360;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bizauto360.auth.AuthService;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.DuplicateResourceException;
import com.bizauto360.crm.CrmService;
import com.bizauto360.crm.dto.CustomerRequest;
import com.bizauto360.crm.dto.CustomerResponse;
import com.bizauto360.tenant.TenantService;
import com.bizauto360.tenant.dto.TenantOnboardRequest;
import com.bizauto360.tenant.dto.TenantOnboardResponse;
import com.bizauto360.user.dto.LoginRequest;
import com.bizauto360.user.dto.LoginResponse;

@SpringBootTest
class Bizauto360BackendApplicationTests {

    @Autowired
    private TenantService tenantService;

    @Autowired
    private AuthService authService;

    @Autowired
    private CrmService crmService;

    @Test
    @DisplayName("Context loads successfully")
    void contextLoads() {
        assertNotNull(tenantService);
        assertNotNull(authService);
        assertNotNull(crmService);
    }

    @Test
    @DisplayName("Test Tenant Onboarding, Login, and Multi-Tenant Isolation")
    void testTenantOnboardingAndIsolation() {
        String uniqueId1 = UUID.randomUUID().toString().substring(0, 8);
        String slug1 = "corp-" + uniqueId1;

        // 1. Onboard Tenant 1
        TenantOnboardRequest req1 = new TenantOnboardRequest();
        req1.setBusinessName("Tenant One Corp");
        req1.setSlug(slug1);
        req1.setFirstName("Ramesh");
        req1.setLastName("Kumar");
        req1.setEmail("ramesh." + uniqueId1 + "@tenant1.com");
        req1.setPassword("SecurePass123!");
        req1.setPhone("9876543210");

        TenantOnboardResponse res1 = tenantService.onboardTenant(req1);
        assertNotNull(res1);
        assertNotNull(res1.getTenantId());
        assertNotNull(res1.getAccessToken());
        assertNotNull(res1.getRefreshToken());

        // 2. Onboard Tenant 2
        String uniqueId2 = UUID.randomUUID().toString().substring(0, 8);
        String slug2 = "corp-" + uniqueId2;

        TenantOnboardRequest req2 = new TenantOnboardRequest();
        req2.setBusinessName("Tenant Two Corp");
        req2.setSlug(slug2);
        req2.setFirstName("Suresh");
        req2.setLastName("Sharma");
        req2.setEmail("suresh." + uniqueId2 + "@tenant2.com");
        req2.setPassword("SecurePass456!");
        req2.setPhone("9123456780");

        TenantOnboardResponse res2 = tenantService.onboardTenant(req2);
        assertNotNull(res2);
        assertNotNull(res2.getTenantId());

        // 3. Duplicate Slug Prevention
        assertThrows(DuplicateResourceException.class, () -> tenantService.onboardTenant(req1));

        // 4. Test Login
        LoginRequest loginReq = new LoginRequest();
        loginReq.setEmail(req1.getEmail());
        loginReq.setPassword("SecurePass123!");

        LoginResponse loginRes = authService.login(res1.getTenantId(), slug1, loginReq);
        assertNotNull(loginRes);
        assertNotNull(loginRes.getAccessToken());
        assertEquals(res1.getTenantId(), loginRes.getTenantId());

        // 5. Test Multi-Tenant CRM Data Isolation
        try {
            // Set Tenant 1 Context
            TenantContext.setTenantId(res1.getTenantId());

            CustomerRequest cust1 = new CustomerRequest();
            cust1.setName("Customer of Tenant 1");
            cust1.setEmail("cust1@example.com");
            cust1.setPhone("9800000001");
            crmService.createCustomer(cust1);

            List<CustomerResponse> tenant1Customers = crmService.listCustomers();
            assertTrue(tenant1Customers.stream().anyMatch(c -> "Customer of Tenant 1".equals(c.getName())));

            // Switch to Tenant 2 Context
            TenantContext.setTenantId(res2.getTenantId());

            // Tenant 2 must NOT see Tenant 1 customer!
            List<CustomerResponse> tenant2Customers = crmService.listCustomers();
            assertFalse(tenant2Customers.stream().anyMatch(c -> "Customer of Tenant 1".equals(c.getName())));

        } finally {
            TenantContext.clear();
        }
    }
}
