# BizAuto360 — Database Design & Schema

BizAuto360 utilizes a single-database, discriminator-column multi-tenant architecture on **MySQL 8.0**. Every tenant's records are segregated using a foreign key reference to `tenants(id)`.

---

## 1. Migration Roadmap (Flyway V1 - V6)

All database schema evolutions are versioned sequentially in `src/main/resources/db/migration/`:

| Version | Migration Script | Description & Tables Created |
| :--- | :--- | :--- |
| **V1** | `V1__create_tenants.sql` | `tenants` (Core tenant workspace and status) |
| **V2** | `V2__create_users_table.sql` | `users` (User credentials, passwords, roles, and branch relations) |
| **V3** | `V3__create_auth_tokens_and_business.sql` | `refresh_tokens`, `user_invitations`, `businesses`, `branches`, `departments` |
| **V4** | `V4__create_crm_modules.sql` | `customers`, `leads`, `lead_activities`, `deals`, `tasks` |
| **V5** | `V5__create_devices_and_automation.sql` | `devices`, `call_events`, `automation_rules`, `automation_executions` |
| **V6** | `V6__create_integrations_ai_billing.sql` | `whatsapp_configs`, `whatsapp_messages`, `sms_configs`, `sms_messages`, `ai_conversations`, `ai_messages`, `knowledge_documents`, `subscription_plans`, `subscriptions`, `payments`, `notifications`, `webhooks` |

---

## 2. Relational Entity Relationship (ER) Schema

```mermaid
erDiagram
    TENANTS ||--o{ USERS : "has members"
    TENANTS ||--o{ BUSINESSES : "owns business profile"
    TENANTS ||--o{ BRANCHES : "operates branches"
    TENANTS ||--o{ CUSTOMERS : "tracks customers"
    TENANTS ||--o{ LEADS : "manages pipeline"
    TENANTS ||--o{ DEVICES : "connects phones"
    TENANTS ||--o{ CALL_EVENTS : "logs calls"
    TENANTS ||--o{ AUTOMATION_RULES : "configures triggers"
    TENANTS ||--o{ SUBSCRIPTIONS : "maintains plan"

    CUSTOMERS ||--o{ CALL_EVENTS : "matched by phone"
    CUSTOMERS ||--o{ DEALS : "associated deals"
    LEADS ||--o{ LEADS_ACTIVITIES : "activity history"
    AUTOMATION_RULES ||--o{ AUTOMATION_EXECUTIONS : "execution logs"
    SUBSCRIPTION_PLANS ||--o{ SUBSCRIPTIONS : "plan tier"
```

---

## 3. Key Table Definitions

### 3.1 `tenants`
- `id` (BIGINT PK AUTO_INCREMENT)
- `slug` (VARCHAR(64) UNIQUE NOT NULL)
- `business_name` (VARCHAR(150) NOT NULL)
- `status` (VARCHAR(30) DEFAULT 'ACTIVE')
- `trial_ends_at` (DATETIME)
- `created_at`, `updated_at` (DATETIME)

### 3.2 `users`
- `id` (BIGINT PK AUTO_INCREMENT)
- `tenant_id` (BIGINT FK -> tenants.id)
- `email` (VARCHAR(150) NOT NULL)
- `password_hash` (VARCHAR(255) NOT NULL)
- `full_name` (VARCHAR(100) NOT NULL)
- `phone` (VARCHAR(25))
- `role` (ENUM: `OWNER`, `ADMIN`, `MANAGER`, `EMPLOYEE`)
- `status` (ENUM: `ACTIVE`, `INACTIVE`, `INVITED`)
- `branch_id` (BIGINT FK -> branches.id)

### 3.3 `call_events`
- `id` (BIGINT PK AUTO_INCREMENT)
- `tenant_id` (BIGINT FK -> tenants.id)
- `device_id` (BIGINT FK -> devices.id)
- `caller_number` (VARCHAR(30) NOT NULL)
- `call_type` (ENUM: `INCOMING`, `OUTGOING`, `MISSED`)
- `duration_seconds` (INT DEFAULT 0)
- `customer_id` (BIGINT FK -> customers.id, NULLABLE)
- `auto_follow_up_sent` (BOOLEAN DEFAULT FALSE)
- `call_timestamp` (DATETIME NOT NULL)

### 3.4 `automation_rules`
- `id` (BIGINT PK AUTO_INCREMENT)
- `tenant_id` (BIGINT FK -> tenants.id)
- `name` (VARCHAR(150) NOT NULL)
- `trigger_type` (VARCHAR(50) NOT NULL) — `MISSED_CALL`, `NEW_LEAD`, `DEAL_WON`
- `action_type` (VARCHAR(50) NOT NULL) — `SEND_WHATSAPP`, `SEND_SMS`, `CREATE_TASK`
- `action_payload` (TEXT)
- `is_active` (BOOLEAN DEFAULT TRUE)
- `execution_count` (BIGINT DEFAULT 0)

---

## 4. Indexing & Optimization Guidelines
1. **Compound Multi-Tenant Indices**: Any high-cardinality table includes a compound index starting with `tenant_id`:
   - `CREATE INDEX idx_customers_tenant_phone ON customers(tenant_id, phone);`
   - `CREATE INDEX idx_calls_tenant_time ON call_events(tenant_id, call_timestamp DESC);`
2. **Foreign Key Constraints**: Standard cascading rules are set to `ON DELETE RESTRICT` or `ON DELETE CASCADE` to prevent orphaned audit rows.
