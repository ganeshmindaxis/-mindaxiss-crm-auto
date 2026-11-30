# BizAuto360 — Architecture & Development Roadmap

## 📌 Vision Overview
BizAuto360 is an enterprise multi-tenant business automation stack combining **telephony call tracking (CONNECTit-style)**, **CRM lead pipelines**, **automated post-call WhatsApp & SMS messaging**, and **in-house / cloud AI sales intelligence**.

---

## 🚀 Phase 1: Current Implementation (Active & Live for Testing)
* **Cloud AI Engine:** Groq High-Speed Inference (`openai/gpt-oss-120b` via active API key).
* **2-Way WhatsApp AI Auto-Chat:** 
  - Dynamic RAG integration reading tenant knowledge base documents (`/ai/knowledge`).
  - Automated conversational replies to customer inquiries (services, pricing, hours, location) via Meta Cloud API / Mock simulator.
* **CONNECTit-Style Post-Call Auto-Messaging:**
  - Automated triggers on **Missed Calls**, **Incoming Calls**, and **Outgoing Calls**.
  - Dynamic template merge tags (`{NAME}`, `{BUSINESS_NAME}`, `{CARD_LINK}`, `{HOURS}`).
  - Anti-spam repeat message time gap controls (e.g., at most once every 24 hours per caller).
  - Blocked caller exclusions.
  - Business operating hours schedule with automatic off-hours / closed auto-reply.
* **Public Digital Business Card & Mini-Website:**
  - Hosted at `/c/:slug` (e.g. `/c/it-solution`).
  - Features 1-click vCard download, 5-star Google review button, PDF product catalog download, and UPI QR code payments.
* **AI Call Intelligence & CRM Pipeline:**
  - Groq AI analysis on call notes and recordings.
  - Generates 2-sentence conversation summary, customer sentiment (`POSITIVE`, `NEUTRAL`, `CONCERNED`), and suggested CRM deal stage (`LEAD`, `QUALIFIED`, `PROPOSAL`, `NEGOTIATION`, `WON`).
  - 1-click stage application directly into CRM leads.
* **Multi-Tenant Architecture:**
  - Isolated database schemas & row-level tenant context (`TenantContext`).
  - Dedicated JWT security filter and role-based permissions (`OWNER`, `ADMIN`, `MEMBER`).

---

## 🔮 Phase 2: In-House Self-Hosted AI Engine (Future Milestone)
* **Objective:** Eliminate all third-party AI cloud dependencies and recurring per-token fees so the software runs perpetually (5–10+ years) with zero API keys.
* **Technology Stack:**
  - **Inference Server:** Ollama / vLLM running locally or on a private GPU/CPU cloud node.
  - **Open-Source Models:** Meta LLaMA 3.2 (3B parameters) or Qwen 2.5 (7B parameters).
  - **Protocol:** Local OpenAI-compatible REST endpoint (`http://localhost:11434/v1`).
* **Cost Profile:**
  - Software & Model Licenses: **₹0 / Free Forever** (Open source / permissive commercial license).
  - Infrastructure: Run on dedicated office PC (₹0 monthly) or an affordable high-RAM cloud VPS (~₹1,200 to ₹1,800 INR/month).
  - Token Limits: **Unlimited 24/7**.

---

## 📱 Phase 3: Android Companion APK (Completed & Integrated ✅)
* Dedicated background Android companion application (`android-companion/`).
* Listens to native `READ_PHONE_STATE` and `READ_CALL_LOG` to automatically sync calls to `/api/v1/calls/log`.
* Persistent Foreground Service with battery optimization exemption for uninterrupted 24/7 background operation.
* Secure Device Pairing via Device API Key (`X-Device-Api-Key`) and server ping verification.
* Built-in Web Dashboard Telephony Simulator in `DevicesPage.jsx` for browser-based testing.

---

## 💳 Phase 4: Commercial Launch & Cloud Production (Remaining 7%)
* Live Razorpay Payment Gateway integration for client self-service subscription checkouts.
* Cloud VPS Docker Compose configuration (`docker-compose.yml` with Nginx, SSL, Spring Boot, MySQL).
