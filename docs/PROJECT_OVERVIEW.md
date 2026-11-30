# BizAuto360 — Project Overview

BizAuto360 is a commercial-grade, multi-tenant B2B SaaS platform specifically engineered for Indian small, medium, and growing enterprises (SMEs). It bridges the gap between everyday business operations (telephony calls, WhatsApp conversations, and on-ground branch sales) and automated enterprise software (CRM, pipeline tracking, event-driven triggers, and AI-driven business intelligence).

---

## 1. Core Vision & Objectives

1. **Zero Lead Leakage**: Automatically intercept staff phone calls using companion Android devices to capture missed calls, incoming inquiries, and client conversations into central CRM records without manual data entry.
2. **Instant Automation**: Trigger real-time, personalized WhatsApp missed-call responses, SMS updates, and internal task assignments within sub-seconds of any customer touchpoint.
3. **Multi-Branch & Departmental Scale**: Provide hierarchical isolation and unified reporting across corporate headquarters, regional offices, and departmental teams (Sales, Accounts, Support).
4. **AI-Empowered Workforce**: Provide an on-premise knowledge assistant powered by Groq's ultra-low-latency `llama-3.3-70b-versatile` model, allowing staff and customers to instantly query catalog prices, warranty rules, and company policies with 100% tenant isolation.
5. **India-First Compliance**: Native support for TRAI DLT SMS compliance headers, GSTIN invoice generation, and Razorpay Indian payment gateways (UPI, Netbanking, Cards, EMI).

---

## 2. Key Modules Summary

| Module | Primary Functionality | Core Technologies |
| :--- | :--- | :--- |
| **Multi-Tenant Engine** | Strict ThreadLocal-based isolation, database-per-tenant-row safety, automatic slug generation, and onboarding. | Spring Boot 4.2.0, Spring Security, Hibernate |
| **Authentication & RBAC** | Stateless JWT tokens, rotating refresh tokens with SHA-256 fingerprinting, role hierarchies (OWNER, ADMIN, MANAGER, EMPLOYEE). | JJWT 0.12.5, BCrypt |
| **Core Business & Branches** | Company profiles, GSTIN validation, branch network management, departmental assignment. | Spring Data JPA, MySQL 8 |
| **Visual CRM & Pipeline** | Customer 360 timeline, Lead lifecycle stages, Kanban Deals pipeline, and priority Task assignments. | Spring Boot, React 18, Tailwind CSS |
| **Telephony & Companion Sync** | Android phone broadcast interception, device API key verification, and automated caller matching. | Android SDK 34, Retrofit 2, OkHttp 3 |
| **Automation Engine** | Event-driven trigger-condition-action workflow executor (`MISSED_CALL`, `NEW_LEAD`, `DEAL_WON`). | Spring Task Executor, Jackson JSON |
| **Meta WhatsApp Cloud API** | Official Meta Cloud API integration, template messaging, and automatic sandbox fallback. | Spring WebClient, Meta Graph API v19.0 |
| **Indian DLT SMS Gateway** | TRAI-compliant SMS dispatch with Entity ID, Header (`BZAUTO`), and Template ID validation. | REST, Indian SMS Gateways |
| **Groq AI Business Intelligence** | Tenant-specific knowledge base indexing and retrieval-augmented conversational AI. | Groq API (`llama-3.3-70b-versatile`) |
| **Subscription & Billing** | Razorpay automated subscription orders, payment signature verification, and GST invoices. | Razorpay Java SDK 1.4.3 |

---

## 3. Deployment Environments
- **Local Development**: Eclipse IDE / IntelliJ, Java 21, MySQL 8.0+, Redis 7.0+, Node 18+.
- **Containerized**: Multi-stage Docker build, Docker Compose stack (`backend`, `mysql`, `redis`).
- **Production Cloud**: AWS ECS / GCP Cloud Run / DigitalOcean Kubernetes with managed MySQL and Redis clusters.
