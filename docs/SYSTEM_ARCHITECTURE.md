# BizAuto360 — System Architecture

BizAuto360 is built using a clean, layered architectural design adhering to Domain-Driven Design (DDD) principles, secure multitenancy, and reactive background processing.

---

## 1. High-Level Architecture Diagram

```mermaid
graph TD
    ClientWeb["Web Dashboard (React 18 + Vite)"] -->|HTTPS / REST API| Gateway["Spring Security Filter Chain"]
    ClientApp["Android Companion Client (Java)"] -->|X-Device-Api-Key| Gateway

    subgraph "Spring Boot 4.2.0 Backend"
        Gateway --> JwtFilter["JwtAuthenticationFilter"]
        JwtFilter --> TenantCtx["TenantContext (ThreadLocal)"]
        
        TenantCtx --> Controllers["Domain Controllers (/api/v1/*)"]
        Controllers --> Services["Business Services"]
        
        Services --> AutoEngine["Automation Engine (Async)"]
        Services --> Repos["Spring Data JPA Repositories"]
    end

    subgraph "External Cloud Integrations"
        AutoEngine -->|Async HTTP| MetaWA["Meta WhatsApp Cloud API"]
        AutoEngine -->|Async HTTP| DltSMS["DLT Indian SMS Gateway"]
        Services -->|Groq API| GroqLLM["Groq Llama-3.3-70b"]
        Services -->|HMAC-SHA256| Razorpay["Razorpay Billing"]
    end

    subgraph "Persistence Layer"
        Repos --> MySQL[("MySQL 8.0 Relational DB (28 Tables)")]
        Services -.-> Redis[("Redis 7.0 Cache & Session")]
    end
```

---

## 2. Layered Component Responsibilities

### 2.1 Security & Ingress Layer
- **`SecurityConfig`**: Enforces stateless session management (`SessionCreationPolicy.STATELESS`), permissive CORS for verified dashboard domains (`localhost:5173`, `localhost:3000`), and role-based URL protection.
- **`JwtAuthenticationFilter`**: Intercepts every incoming request:
  1. Validates the `Authorization: Bearer <JWT>` header.
  2. Extracts authenticated user email, role, and strictly extracts `tenantId`.
  3. Populates `TenantContext.setTenantId(tenantId)` for the thread duration.
  4. Guarantees `TenantContext.clear()` in a `finally` block to prevent thread pool contamination in servlet worker threads.

### 2.2 Domain & Application Layer
- Each business domain (`tenant`, `user`, `business`, `crm`, `call`, `device`, `automation`, `messaging`, `ai`, `subscription`) is encapsulated with:
  - **Entity**: JPA relational mapping with foreign key relations, indices, and audit timestamps.
  - **Repository**: Spring Data JPA query interface with mandatory `tenantId` query predicates.
  - **Service**: Transactional boundary (`@Transactional`) implementing business logic, validations, and event triggers.
  - **Controller**: REST endpoint exposing standardized `ApiResponse<T>` JSON envelopes.

### 2.3 Event & Automation Engine
- When an event occurs (e.g., an incoming call is logged by the Android Companion client):
  1. `CallEventService` saves the call record and attempts to match the caller phone against `CustomerRepository.findByTenantIdAndPhone`.
  2. If the call is classified as `MISSED`, an event is emitted to `AutomationService.triggerEvent("MISSED_CALL", context)`.
  3. Active `automation_rules` for the tenant are evaluated.
  4. If conditions match, action executors dispatch WhatsApp notifications or create CRM tasks asynchronously.

---

## 3. Resiliency & Fallback Strategy
- External cloud integrations (Meta WhatsApp, DLT SMS, Groq AI, Razorpay) are configured with graceful mock fallbacks. If an API key is missing or invalid in local sandbox testing, the system logs the simulated payload, persists the transaction with a `MOCK_SANDBOX` status, and returns a successful response rather than throwing a blocking 500 Internal Server Error.
