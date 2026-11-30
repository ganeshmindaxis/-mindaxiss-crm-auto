# BizAuto360 — Razorpay Indian Billing Setup Guide

BizAuto360 utilizes Razorpay's API to manage recurring SaaS subscription orders, customer payments (UPI, Netbanking, Credit/Debit cards), and webhook callbacks.

---

## 1. Razorpay Dashboard Credentials

1. Log in to [dashboard.razorpay.com](https://dashboard.razorpay.com).
2. Switch to **Test Mode** (or Live Mode for production).
3. Navigate to **Settings** > **API Keys** and generate:
   - **Key ID**: `rzp_test_...`
   - **Key Secret**: Secure hexadecimal secret.
4. Set Webhook URL:
   - `https://your-domain.com/api/v1/webhooks/razorpay`
   - Secret: Shared webhook signature secret.

---

## 2. Configuration Properties

```properties
bizauto.razorpay.key-id=${RAZORPAY_KEY_ID:rzp_test_dummy}
bizauto.razorpay.key-secret=${RAZORPAY_KEY_SECRET:rzp_secret_dummy}
bizauto.razorpay.webhook-secret=${RAZORPAY_WEBHOOK_SECRET:bizauto_webhook_secret}
```

---

## 3. Subscription & Payment Flow

```mermaid
sequenceDiagram
    participant Customer
    participant Frontend
    participant SubscriptionController
    participant RazorpayAPI

    Customer->>Frontend: Select Plan (e.g. PROFESSIONAL ₹2,499)
    Frontend->>SubscriptionController: POST /api/v1/subscriptions/create-order
    SubscriptionController->>RazorpayAPI: Create Order (amount in paise)
    RazorpayAPI-->>SubscriptionController: Order ID (order_...)
    SubscriptionController-->>Frontend: Return Order Details
    Frontend->>Customer: Launch Razorpay Standard Checkout
    Customer->>Frontend: Complete Payment (UPI / Netbanking)
    Frontend->>SubscriptionController: POST /api/v1/subscriptions/verify-payment (signature)
    SubscriptionController->>SubscriptionController: HMAC-SHA256 signature verification
    SubscriptionController->>SubscriptionController: Activate Subscription & Issue GST Invoice
    SubscriptionController-->>Frontend: Success Response
```

---

## 4. Cryptographic Signature Verification
To prevent tampering or forged payment callbacks, `SubscriptionService` strictly verifies the payment signature using HMAC SHA-256:

$$\text{calculatedSignature} = \text{HMAC-SHA256}(\text{orderId} + "|" + \text{paymentId}, \text{keySecret})$$

If the signature does not match, the transaction is rejected and logged as a security alert.
