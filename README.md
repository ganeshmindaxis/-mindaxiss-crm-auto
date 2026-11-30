# BizAuto360 — AI-Powered Business Automation Platform for Indian Enterprises

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-4.2.0-brightgreen.svg" alt="Spring Boot 4.2.0" />
  <img src="https://img.shields.io/badge/Java-21_LTS-orange.svg" alt="Java 21 LTS" />
  <img src="https://img.shields.io/badge/React-18-blue.svg" alt="React 18" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue.svg" alt="MySQL 8" />
  <img src="https://img.shields.io/badge/Multi--Tenant-100%25_Isolated-success.svg" alt="Multi-Tenant" />
  <img src="https://img.shields.io/badge/Groq_AI-Llama--3.3--70B-purple.svg" alt="Groq AI" />
  <img src="https://img.shields.io/badge/Billing-Razorpay_Verified-blueviolet.svg" alt="Razorpay" />
</p>

---

## 🌟 Executive Summary

**BizAuto360** is a commercial-grade, multi-tenant B2B SaaS platform specifically engineered to automate operations, sales pipelines, and customer communications for Indian small, medium, and growing enterprises (SMEs).

It bridges the critical gap between daily mobile phone conversations and backend enterprise software:
- 📱 **Android Telephony Sync**: Intercepts incoming, outgoing, and missed calls from staff phones in real time.
- ⚡ **Event-Driven Automation**: Triggers instant WhatsApp missed-call replies and assigns internal follow-up tasks.
- 👥 **Visual CRM & Pipeline**: Tracks Customer 360 records, Lead stages, Kanban Deals, and Multi-Branch teams.
- 💬 **Meta WhatsApp Cloud API & TRAI DLT SMS**: High-deliverability transactional messaging with sandbox mock fallbacks.
- 🤖 **Groq AI Assistant (Llama-3.3-70B)**: Ultra-fast retrieval-augmented question answering over business documents.
- 💳 **Razorpay Indian Billing**: Turnkey subscription management, UPI/Netbanking payments, and GST-compliant invoices.

---

## 🏛️ System Architecture

```mermaid
graph TD
    ClientWeb["Web Dashboard (React 18 + Vite)"] -->|REST / JSON| Gateway["Spring Security Filter Chain"]
    ClientApp["Android Companion Client (Java)"] -->|X-Device-Api-Key| Gateway

    subgraph "Spring Boot 4.2.0 Backend"
        Gateway --> JwtFilter["JwtAuthenticationFilter"]
        JwtFilter --> TenantCtx["TenantContext (ThreadLocal)"]
        TenantCtx --> Controllers["Domain Controllers (/api/v1/*)"]
        Controllers --> Services["Business Services Layer"]
        Services --> AutoEngine["Automation Engine"]
        Services --> Repos["Spring Data JPA Repositories"]
    end

    subgraph "External Integrations"
        AutoEngine -->|Graph API v19.0| MetaWA["Meta WhatsApp Cloud API"]
        AutoEngine -->|TRAI DLT| DltSMS["Indian SMS Gateway"]
        Services -->|Llama-3.3-70B| GroqAI["Groq Cloud AI"]
        Services -->|HMAC-SHA256| Razorpay["Razorpay Gateway"]
    end

    subgraph "Persistence"
        Repos --> MySQL[("MySQL 8.0 (28 Tables)")]
        Services -.-> Redis[("Redis 7.0 Cache")]
    end
```

---

## 🚀 Quickstart Guide

### 1. Prerequisites
- **Java**: JDK 21+ (`java -version`)
- **Database**: MySQL 8.0+ running on port `3306` with database `bizauto`
- **Node.js**: v18+ for the React frontend
- **Android Studio**: Hedgehog or newer for the companion mobile app

### 2. Start Backend in Eclipse IDE or CLI
1. Open project in **Eclipse IDE** (`File > Open Projects from File System...`).
2. Run `com.bizauto360.Bizauto360BackendApplication` as a **Java Application**.
3. The server starts on `http://localhost:8080`.

### 3. Start Frontend Dashboard
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

### 4. Run with Docker Compose
```bash
docker-compose up -d --build
```

---

## 📚 Documentation Index

Complete production documentation is available in the [`docs/`](file:///C:/Users/HP/Downloads/bizauto360-backend/docs) directory:

1. [Project Overview](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/PROJECT_OVERVIEW.md)
2. [System Architecture](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/SYSTEM_ARCHITECTURE.md)
3. [Database Design & Schema](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/DATABASE_DESIGN.md)
4. [API Documentation](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/API_DOCUMENTATION.md)
5. [Authentication & Security](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/AUTHENTICATION_GUIDE.md)
6. [Tenant Isolation Architecture](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/TENANT_ISOLATION.md)
7. [Automation Engine](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/AUTOMATION_ENGINE.md)
8. [Meta WhatsApp Cloud API Setup](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/WHATSAPP_SETUP.md)
9. [Indian DLT SMS Setup](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/SMS_DLT_SETUP.md)
10. [Groq AI Intelligence Setup](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/GROQ_AI_SETUP.md)
11. [Razorpay Billing Setup](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/RAZORPAY_SETUP.md)
12. [Android Companion Setup](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/ANDROID_SETUP.md)
13. [Frontend Setup](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/FRONTEND_SETUP.md)
14. [Deployment & DevOps Guide](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/DEPLOYMENT_GUIDE.md)
15. [Environment Variables](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/ENVIRONMENT_VARIABLES.md)
16. [Testing Guide](file:///C:/Users/HP/Downloads/bizauto360-backend/docs/TESTING_GUIDE.md)

---

## 🛡️ Strict Multi-Tenant Isolation

BizAuto360 implements zero-trust tenant isolation:
- `TenantContext` stores tenant identity in ThreadLocal memory for every request.
- `JwtAuthenticationFilter` validates signed cryptographic claims and clears `TenantContext` in a `finally` block.
- All database queries strictly join on `tenant_id`, completely preventing Insecure Direct Object References (IDOR).

---

## 📄 License
Commercial proprietary software. Copyright &copy; 2026 BizAuto360. All rights reserved.
