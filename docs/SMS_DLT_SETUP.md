# BizAuto360 — Indian Telecom DLT SMS Setup Guide

Under Telecom Regulatory Authority of India (TRAI) regulations, commercial transactional and promotional SMS sent across Indian networks must comply with Distributed Ledger Technology (DLT) mandate.

---

## 1. DLT Compliance Requirements

To send SMS in India, enterprises must complete registrations on a DLT portal (e.g. Jio, Airtel, Vodafone Idea, or BSNL):

1. **Entity Registration**: Register business Entity to receive a 19-digit **Principal Entity ID (PE ID)**.
2. **Sender ID (Header)**: Register a 6-character alpha header (e.g., `BZAUTO`).
3. **Template Registration**: Register message templates with dynamic variable placeholders (e.g. `{#var#}`). Each template receives an official **DLT Content Template ID**.

---

## 2. Configuration Properties

Configure DLT headers and gateway credentials in `application.properties`:

```properties
bizauto.sms.provider=${SMS_PROVIDER:mock}
bizauto.sms.api-key=${SMS_API_KEY:mock_key}
bizauto.sms.sender-id=${SMS_SENDER_ID:BZAUTO}
bizauto.sms.entity-id=${SMS_ENTITY_ID:1701159876543210}
```

---

## 3. Dispatched Message Handling

When `SmsService.sendSms(...)` is called:
1. Validates the recipient phone number format (standard E.164, e.g. `+91 98201 12345`).
2. Checks whether live SMS credentials exist:
   - **Production Mode**: Calls the configured Indian SMS gateway API passing `sender_id`, `entity_id`, and `template_id`.
   - **Sandbox Fallback Mode**: Logs the simulated delivery and marks the message as `DELIVERED_SANDBOX`.
3. Stores delivery receipts in `sms_messages` table for reporting and audit logs.
