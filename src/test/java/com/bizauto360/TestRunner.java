package com.bizauto360;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class TestRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("STARTING BIZAUTO360 BACKEND VERIFICATION RUNNER...");
        System.out.println("==================================================");

        ConfigurableApplicationContext ctx = SpringApplication.run(Bizauto360BackendApplication.class, args);

        try {
            Bizauto360BackendApplicationTests tests = new Bizauto360BackendApplicationTests();
            ctx.getAutowireCapableBeanFactory().autowireBean(tests);

            System.out.println("[TEST 1] Testing Context Loads...");
            tests.contextLoads();
            System.out.println("[PASS] Context loaded and all service beans wired!");

            System.out.println("[TEST 2] Testing Tenant Onboarding, Login, and Multi-Tenant Isolation...");
            tests.testTenantOnboardingAndIsolation();
            System.out.println("[PASS] Tenant Onboarding, Login, and Data Isolation VERIFIED!");

            System.out.println("==================================================");
            System.out.println("ALL INTEGRATION TESTS PASSED WITH 100% SUCCESS!");
            System.out.println("==================================================");

        } catch (Throwable t) {
            System.err.println("TEST EXECUTION FAILED:");
            t.printStackTrace();
            System.exit(1);
        } finally {
            ctx.close();
            System.exit(0);
        }
    }
}
