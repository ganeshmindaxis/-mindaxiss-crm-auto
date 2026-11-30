CREATE TABLE IF NOT EXISTS whatsapp_configs (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL UNIQUE,
    phone_number_id VARCHAR(100),
    waba_id VARCHAR(100),
    access_token VARCHAR(500),
    webhook_verify_token VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    mock_mode BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_whatsapp_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS whatsapp_messages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    recipient_phone VARCHAR(20) NOT NULL,
    message_type VARCHAR(30) NOT NULL,
    template_name VARCHAR(100),
    content TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'SENT',
    whatsapp_message_id VARCHAR(150),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_whatsapp_msg_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_whatsapp_msg_tenant ON whatsapp_messages(tenant_id);

CREATE TABLE IF NOT EXISTS sms_configs (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL UNIQUE,
    provider_name VARCHAR(50) DEFAULT 'MOCK',
    api_key VARCHAR(255),
    sender_id VARCHAR(50),
    entity_id VARCHAR(50),
    mock_mode BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_sms_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sms_messages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    dlt_template_id VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'SENT',
    provider_response TEXT,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_sms_msg_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_sms_msg_tenant ON sms_messages(tenant_id);

CREATE TABLE IF NOT EXISTS ai_conversations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT,
    title VARCHAR(200) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_ai_conv_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_ai_conv_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);
CREATE INDEX idx_ai_conv_tenant ON ai_conversations(tenant_id);

CREATE TABLE IF NOT EXISTS ai_messages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    content TEXT NOT NULL,
    tokens_used INT DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_ai_msg_conv FOREIGN KEY (conversation_id) REFERENCES ai_conversations(id) ON DELETE CASCADE
);
CREATE INDEX idx_ai_msg_conv ON ai_messages(conversation_id);

CREATE TABLE IF NOT EXISTS knowledge_documents (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    source_type VARCHAR(50) DEFAULT 'TEXT',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_knowledge_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_knowledge_tenant ON knowledge_documents(tenant_id);

CREATE TABLE IF NOT EXISTS subscription_plans (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    price_monthly DECIMAL(10, 2) NOT NULL,
    price_yearly DECIMAL(10, 2) NOT NULL,
    max_users INT NOT NULL,
    max_customers INT NOT NULL,
    max_ai_tokens INT NOT NULL,
    features TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL UNIQUE,
    plan_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'TRIAL',
    billing_cycle VARCHAR(20) NOT NULL DEFAULT 'MONTHLY',
    current_period_start DATETIME(6) NOT NULL,
    current_period_end DATETIME(6) NOT NULL,
    razorpay_subscription_id VARCHAR(100),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_sub_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_sub_plan FOREIGN KEY (plan_id) REFERENCES subscription_plans(id)
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    razorpay_payment_id VARCHAR(100),
    razorpay_order_id VARCHAR(100),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_payments_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_payments_tenant ON payments(tenant_id);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL DEFAULT 'INFO',
    read_status BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_notifications_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_notifications_tenant ON notifications(tenant_id);

CREATE TABLE IF NOT EXISTS webhooks (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    endpoint_url VARCHAR(500) NOT NULL,
    secret_key VARCHAR(255) NOT NULL,
    subscribed_events VARCHAR(500) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_webhooks_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_webhooks_tenant ON webhooks(tenant_id);

-- Insert Default SaaS Plans
INSERT IGNORE INTO subscription_plans (name, price_monthly, price_yearly, max_users, max_customers, max_ai_tokens, features)
VALUES 
('STARTER', 999.00, 9990.00, 3, 500, 50000, 'CRM, WhatsApp Mock, 1 Device, Basic Analytics'),
('PROFESSIONAL', 2499.00, 24990.00, 10, 5000, 200000, 'CRM, WhatsApp Cloud API, Indian SMS, 5 Devices, AI Assistant, Automation'),
('BUSINESS', 4999.00, 49990.00, 25, 20000, 1000000, 'Full Automation Engine, Multi-Branch, AI Knowledge Base, Razorpay Billing, Priority Support'),
('ENTERPRISE', 9999.00, 99990.00, 100, 100000, 5000000, 'Unlimited Branches, Custom DLT SMS, Dedicated Support, Custom Webhooks, Full API Access');
