# BizAuto360 — Meta WhatsApp Cloud API Setup Guide

BizAuto360 integrates with Meta's official WhatsApp Business Cloud API (Graph API v19.0) to dispatch verified, high-deliverability messages to Indian customers.

---

## 1. Meta Developer Portal Configuration

1. **Create Meta App**:
   - Go to [developers.facebook.com](https://developers.facebook.com).
   - Click **My Apps** > **Create App** > Select **Business** type.
   - Add the **WhatsApp** product to your app.

2. **Obtain API Credentials**:
   - **Phone Number ID**: Available under WhatsApp > API Setup (e.g. `1092837482910`).
   - **WhatsApp Business Account ID (WABA)**: Identifies your business entity.
   - **System User Permanent Access Token**: Generate in Meta Business Manager under System Users with `whatsapp_business_messaging` and `whatsapp_business_management` permissions.

3. **Configure Webhook**:
   - Webhook Callback URL: `https://your-domain.com/api/v1/webhooks/whatsapp`
   - Verify Token: A secret string set in your environment variables (`WHATSAPP_WEBHOOK_VERIFY_TOKEN`).
   - Subscriptions: Subscribe to `messages`.

---

## 2. Environment Variables Configuration

Set these variables in `application.properties` or system environment:

```properties
bizauto.whatsapp.api-url=https://graph.facebook.com/v19.0
bizauto.whatsapp.phone-number-id=${WHATSAPP_PHONE_NUMBER_ID:1092837482910}
bizauto.whatsapp.access-token=${WHATSAPP_ACCESS_TOKEN:EAAB...}
bizauto.whatsapp.webhook-verify-token=${WHATSAPP_VERIFY_TOKEN:bizauto360_secure_token}
```

---

## 3. Resilient Sandbox Mock Mode

When developing locally or if valid Meta credentials are not supplied:
1. `WhatsAppService` detects the absence or mock value of `access-token`.
2. Instead of throwing an HTTP error, it logs the outgoing message to the backend console:
   ```
   [WHATSAPP MOCK DISPATCH] Recipient: +91 98201 12345 | Message: Namaste! We missed your call...
   ```
3. A record is inserted into the `whatsapp_messages` table with status `MOCK_DELIVERED`.
4. This ensures full end-to-end automation testing without requiring active Meta billing.
