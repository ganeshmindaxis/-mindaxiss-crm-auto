# BizAuto360 — API Documentation

All endpoints return a standardized JSON response envelope:
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... }
}
```

---

## 1. Authentication & Onboarding Endpoints

### 1.1 Atomic Tenant Onboarding
- **Endpoint**: `POST /api/v1/tenants/onboard`
- **Access**: Public
- **Request Body**:
```json
{
  "businessName": "Sharma Logistics & Co",
  "slug": "sharma-logistics",
  "ownerName": "Rajesh Sharma",
  "email": "rajesh@sharmalogistics.com",
  "phone": "+91 9876543210",
  "password": "SecurePassword123!",
  "industry": "Retail & Distribution",
  "branchName": "Main Headquarters",
  "city": "Mumbai",
  "state": "Maharashtra"
}
```
- **Response**: Returns created Tenant, Owner profile, and JWT authentication tokens.

### 1.2 User Login
- **Endpoint**: `POST /api/v1/auth/login`
- **Access**: Public
- **Request Body**:
```json
{
  "email": "rajesh@sharmalogistics.com",
  "password": "SecurePassword123!",
  "tenantSlug": "sharma-logistics"
}
```

### 1.3 Refresh Token Rotation
- **Endpoint**: `POST /api/v1/auth/refresh`
- **Access**: Public
- **Request Body**:
```json
{
  "refreshToken": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

---

## 2. CRM & Pipeline Endpoints

| Method | Endpoint | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/crm/customers` | List all tenant customers | `EMPLOYEE`+ |
| `POST` | `/api/v1/crm/customers` | Create new customer record | `EMPLOYEE`+ |
| `GET` | `/api/v1/crm/leads` | List leads pipeline | `EMPLOYEE`+ |
| `POST` | `/api/v1/crm/leads` | Ingest new sales lead | `EMPLOYEE`+ |
| `GET` | `/api/v1/crm/deals` | List deals pipeline | `EMPLOYEE`+ |
| `POST` | `/api/v1/crm/deals` | Create new deal | `MANAGER`+ |
| `GET` | `/api/v1/crm/tasks` | List action tasks | `EMPLOYEE`+ |
| `GET` | `/api/v1/crm/stats` | Pipeline metrics & KPI counts | `EMPLOYEE`+ |

---

## 3. Telephony & Companion Sync Endpoints

### 3.1 Upload Call Event (Android Client)
- **Endpoint**: `POST /api/v1/calls/log`
- **Header**: `X-Device-Api-Key: <DEVICE_API_KEY>`
- **Request Body**:
```json
{
  "callerNumber": "+91 98201 12345",
  "callType": "MISSED",
  "durationSeconds": 0,
  "callTimestamp": 1700650000000
}
```

### 3.2 List Call Logs
- **Endpoint**: `GET /api/v1/calls`
- **Access**: Authenticated JWT (`EMPLOYEE`+)

---

## 4. Automation & Messaging Endpoints

### 4.1 Create Automation Rule
- **Endpoint**: `POST /api/v1/automation/rules`
- **Request Body**:
```json
{
  "name": "Instant WhatsApp on Missed Call",
  "triggerType": "MISSED_CALL",
  "actionType": "SEND_WHATSAPP",
  "actionPayload": "{\"message\": \"Namaste! We missed your call.\"}",
  "active": true
}
```

### 4.2 Send WhatsApp Message
- **Endpoint**: `POST /api/v1/messages/whatsapp/send`
- **Request Body**:
```json
{
  "recipientPhone": "+91 98201 12345",
  "messageBody": "Namaste! Your order is ready."
}
```

### 4.3 Send DLT SMS
- **Endpoint**: `POST /api/v1/messages/sms/send`
- **Request Body**:
```json
{
  "recipientPhone": "+91 98201 12345",
  "messageBody": "Your OTP is 482910. - BZAUTO",
  "templateId": "1107161589123456789"
}
```

---

## 5. AI Knowledge Base & Chat Endpoints

### 5.1 Chat with Groq AI Assistant
- **Endpoint**: `POST /api/v1/ai/chat`
- **Request Body**:
```json
{
  "message": "What is our warranty policy on brake pads?"
}
```

### 5.2 Add Knowledge Document
- **Endpoint**: `POST /api/v1/ai/knowledge`
- **Request Body**:
```json
{
  "title": "Warranty Policy 2026",
  "content": "All replacement brake pads come with 6 months warranty..."
}
```

---

## 6. Subscriptions & Razorpay Billing Endpoints

### 6.1 Create Razorpay Order
- **Endpoint**: `POST /api/v1/subscriptions/create-order`
- **Request Body**:
```json
{
  "planName": "PROFESSIONAL"
}
```

### 6.2 Verify Razorpay Payment
- **Endpoint**: `POST /api/v1/subscriptions/verify-payment`
- **Request Body**:
```json
{
  "razorpayPaymentId": "pay_98a72b163e9f",
  "razorpayOrderId": "order_71b9c20a44d",
  "razorpaySignature": "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
  "planName": "PROFESSIONAL"
}
```
