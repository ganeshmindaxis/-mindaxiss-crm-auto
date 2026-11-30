# BizAuto360 — Tenant Isolation & Security Architecture

Multi-tenant data isolation is the cornerstone of BizAuto360. In an enterprise B2B SaaS platform handling confidential customer phone calls, deal values, and pricing knowledge, cross-tenant data leaks must be technically impossible.

---

## 1. The ThreadLocal `TenantContext` Pattern

BizAuto360 enforces isolation strictly on the server-side via `TenantContext`:

```java
public class TenantContext {
    private static final ThreadLocal<Long> CURRENT_TENANT = new ThreadLocal<>();

    public static void setTenantId(Long tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static Long getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
```

---

## 2. Request Lifecycle & Automatic Cleanup

1. The HTTP request reaches `JwtAuthenticationFilter`.
2. The filter extracts and verifies the signed JWT token.
3. The cryptographic claim `tenantId` is set into `TenantContext.setTenantId(tenantId)`.
4. The service layer reads `TenantContext.getTenantId()` to scope every SQL query.
5. In a mandatory `finally` block, `TenantContext.clear()` is executed:

```java
try {
    filterChain.doFilter(request, response);
} finally {
    TenantContext.clear();
}
```
*Why this is critical:* In Spring Boot / Tomcat, thread pools reuse worker threads. Without `TenantContext.clear()` in the `finally` block, a subsequent request on the same thread could unintentionally inherit a previous user's tenant ID.

---

## 3. IDOR Prevention (Insecure Direct Object Reference)

- **Rule 1**: Endpoints NEVER accept `tenantId` from client-provided query parameters, path variables, or request bodies for authorization.
- **Rule 2**: Every database repository query is scoped by `tenantId`:
  ```sql
  SELECT * FROM customers WHERE id = :customerId AND tenant_id = :tenantId
  ```
- **Rule 3**: If a malicious user attempts to request an entity ID belonging to another tenant (`/api/v1/crm/customers/999`), the query returns `Optional.empty()`, resulting in a safe `404 ResourceNotFoundException` rather than exposing the foreign data.
