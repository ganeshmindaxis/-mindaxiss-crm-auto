# BizAuto360 — Authentication & Security Guide

BizAuto360 employs a zero-trust, stateless JWT authentication architecture combined with secure refresh token rotation and role-based access control (RBAC).

---

## 1. Authentication Lifecycle

```mermaid
sequenceDiagram
    participant User
    participant Frontend
    participant AuthController
    participant JwtService
    participant DB

    User->>Frontend: Enter Email, Password, Tenant Slug
    Frontend->>AuthController: POST /api/v1/auth/login
    AuthController->>DB: Find User by Tenant & Email
    AuthController->>AuthController: BCrypt.checkpw(password)
    AuthController->>JwtService: generateToken(user, tenantId)
    AuthController->>DB: Save hashed RefreshToken
    AuthController-->>Frontend: Return AccessToken (1h) & RefreshToken (7d)
    Frontend->>Frontend: Store tokens securely in Memory & LocalStorage
```

---

## 2. JWT Claims Specification

Every JWT issued by BizAuto360 contains cryptographic assertions:
```json
{
  "sub": "rajesh@sharmalogistics.com",
  "userId": 1,
  "tenantId": 1,
  "tenantSlug": "sharma-logistics",
  "role": "OWNER",
  "iat": 1700650000,
  "exp": 1700653600
}
```

---

## 3. Refresh Token Rotation (RTR)
- Refresh tokens are single-use UUID tokens.
- When an access token expires (after 60 minutes), the frontend calls `POST /api/v1/auth/refresh`.
- The backend validates the existing refresh token, revokes it immediately, and issues a brand-new access token and refresh token pair.
- If an old/revoked token is used, the system detects potential token theft and revokes all active refresh tokens for that user account.

---

## 4. Role-Based Access Control (RBAC)

BizAuto360 defines 4 hierarchical roles:

| Role | Permissions & Scope |
| :--- | :--- |
| **`OWNER`** | Complete system access: tenant onboarding, billing, Stripe/Razorpay accounts, company deletion, member management, all branch data. |
| **`ADMIN`** | Management access: team invitations, automation rule creation, integrations (WhatsApp, SMS, Groq AI), branch creation. |
| **`MANAGER`** | Supervisory access: deals approvals, assigning tasks to team members, viewing branch-level analytics. |
| **`EMPLOYEE`** | Operational access: viewing assigned customers, logging calls, updating lead status, creating follow-up tasks. |
