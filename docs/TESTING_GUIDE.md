# BizAuto360 — Testing & Quality Assurance Guide

BizAuto360 is built with thorough automated test coverage spanning unit tests, integration tests, and multi-tenant security verification.

---

## 1. Running Automated Backend Tests

Run tests using Maven:
```bash
./mvnw test
```

Or using JDK directly:
```powershell
java -cp "target/classes;target/test-classes;..." org.junit.platform.console.ConsoleLauncher --scan-classpath
```

---

## 2. Test Suites Overview

### 2.1 Multi-Tenant Isolation Tests (`TenantIsolationTest.java`)
- Verifies that `TenantContext` safely stores and clears the tenant ID per thread.
- Confirms that query operations executed under Tenant A return zero records belonging to Tenant B.
- Tests IDOR resistance when passing unauthorized resource IDs.

### 2.2 Authentication & Security Tests (`AuthServiceTest.java`)
- Verifies password hashing with BCrypt.
- Tests JWT token emission and cryptographic signature verification.
- Validates single-use refresh token rotation and revocation.

### 2.3 CRM & Pipeline Tests (`CrmServiceTest.java`)
- Validates customer creation with phone deduplication.
- Tests lead conversion into active customer records.
- Tests stage progression logic in deals pipelines.

### 2.4 Automation Engine Tests (`AutomationServiceTest.java`)
- Tests missed call event ingestion triggering `SEND_WHATSAPP`.
- Verifies execution history logging in `automation_executions`.
- Validates that disabled rules are properly skipped.

---

## 3. End-to-End (E2E) Manual Smoke Test Checklist

| Step | Action | Expected Result |
| :--- | :--- | :--- |
| 1 | Visit `http://localhost:5173/onboard` | Registration form loads smoothly |
| 2 | Complete onboarding with a new company | Tenant, Owner, and Business created; redirected to Dashboard |
| 3 | Navigate to CRM > Add Customer | Customer displays in table with tags and city |
| 4 | Navigate to Devices > Register New Device | Device API Key generated and displayed |
| 5 | Post a simulated call event via cURL with API key | Call appears in Calls Hub with matching customer name |
| 6 | Check Automation Logs | WhatsApp follow-up execution record logged |
| 7 | Ask a question in Groq AI chat | AI responds in sub-second latency with company context |
