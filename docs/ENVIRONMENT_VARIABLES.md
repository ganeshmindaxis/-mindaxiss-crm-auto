# BizAuto360 — Environment Variables Reference

Below is the complete configuration matrix of environment variables for BizAuto360.

| Environment Variable | Description | Default / Example Value | Mandatory |
| :--- | :--- | :--- | :--- |
| **`SERVER_PORT`** | Port on which Spring Boot runs | `8080` | No |
| **`SPRING_DATASOURCE_URL`** | JDBC connection string | `jdbc:mysql://localhost:3306/bizauto?useSSL=false&serverTimezone=UTC` | Yes |
| **`SPRING_DATASOURCE_USERNAME`**| MySQL user | `admin` | Yes |
| **`SPRING_DATASOURCE_PASSWORD`**| MySQL password | `root` | Yes |
| **`SPRING_DATA_REDIS_HOST`** | Redis host | `localhost` | No |
| **`SPRING_DATA_REDIS_PORT`** | Redis port | `6379` | No |
| **`JWT_SECRET`** | 256-bit secret key for HMAC-SHA256 signing | `404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970` | Yes |
| **`JWT_EXPIRATION_MS`** | JWT access token lifetime | `3600000` (1 hour) | No |
| **`JWT_REFRESH_EXPIRATION_MS`** | Refresh token lifetime | `604800000` (7 days) | No |
| **`WHATSAPP_PHONE_NUMBER_ID`** | Meta WhatsApp Business Phone Number ID | `1092837482910` | For Live WhatsApp |
| **`WHATSAPP_ACCESS_TOKEN`** | Meta Graph API permanent access token | `EAAB...` | For Live WhatsApp |
| **`WHATSAPP_VERIFY_TOKEN`** | Webhook verification secret token | `bizauto360_webhook_verify` | No |
| **`SMS_PROVIDER`** | Indian DLT SMS provider name | `mock` / `fast2sms` / `msg91` | No |
| **`SMS_API_KEY`** | DLT SMS Gateway API key | `mock_key` | For Live SMS |
| **`SMS_SENDER_ID`** | 6-character TRAI approved alpha header | `BZAUTO` | No |
| **`SMS_ENTITY_ID`** | 19-digit TRAI Principal Entity ID | `1701159876543210` | For Live SMS |
| **`GROQ_API_KEY`** | Groq Cloud API key | `gsk_...` | For Live Groq AI |
| **`GROQ_MODEL`** | LLM model identifier | `llama-3.3-70b-versatile` | No |
| **`RAZORPAY_KEY_ID`** | Razorpay Indian payment gateway Key ID | `rzp_test_...` | For Live Billing |
| **`RAZORPAY_KEY_SECRET`** | Razorpay Key Secret | `mock_secret` | For Live Billing |
| **`RAZORPAY_WEBHOOK_SECRET`** | Razorpay Webhook HMAC secret | `bizauto_webhook_secret` | No |
