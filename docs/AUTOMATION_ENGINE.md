# BizAuto360 — Automation Engine Specification

The BizAuto360 Automation Engine is an event-driven workflow orchestrator designed to eliminate manual business follow-ups for Indian SMEs.

---

## 1. Architecture: Triggers -> Conditions -> Actions

```mermaid
graph LR
    Event["System Event (e.g. MISSED_CALL)"] --> Engine["Automation Engine"]
    Engine --> FetchRules["Fetch Active Rules for Tenant"]
    FetchRules --> Evaluate["Evaluate Conditions (JSON)"]
    Evaluate -->|Match| Dispatcher["Action Dispatcher (Async)"]
    Dispatcher --> WhatsApp["Send WhatsApp via Meta"]
    Dispatcher --> SMS["Send DLT SMS"]
    Dispatcher --> Task["Create CRM Follow-Up Task"]
    Dispatcher --> Log["Record Execution in DB"]
```

---

## 2. Supported Triggers

| Trigger Identifier | Triggered When | Example Context Data |
| :--- | :--- | :--- |
| **`MISSED_CALL`** | An Android companion device logs an unanswered incoming call. | `callerNumber`, `deviceId`, `timestamp` |
| **`NEW_LEAD`** | A lead is submitted from web forms, WhatsApp inquiries, or manually. | `leadId`, `phone`, `source`, `value` |
| **`DEAL_WON`** | A sales rep advances a deal stage to `WON`. | `dealId`, `dealValue`, `customerId` |
| **`PAYMENT_RECEIVED`** | Razorpay payment webhook confirms invoice settlement. | `paymentId`, `amount`, `orderId` |

---

## 3. Supported Actions

| Action Identifier | Parameters & Behavior |
| :--- | :--- |
| **`SEND_WHATSAPP`** | Uses Meta Cloud API to send an approved template or dynamic greeting message to the customer's phone number. |
| **`SEND_SMS`** | Dispatches an approved TRAI DLT transactional SMS with sender ID `BZAUTO`. |
| **`CREATE_TASK`** | Generates an action item assigned to the branch manager or sales rep with due date. |

---

## 4. Execution Logging & Audit Trail
Every triggered execution is persisted in the `automation_executions` table with:
- `rule_id`: Reference to rule.
- `trigger_type`: Event that initiated the execution.
- `status`: `SUCCESS`, `FAILED`, or `SKIPPED`.
- `target_phone`: Destination phone number.
- `payload`: Exact JSON delivered.
- `executed_at`: Timestamp.
