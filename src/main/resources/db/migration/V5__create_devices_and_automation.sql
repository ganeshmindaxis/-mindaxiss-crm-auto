CREATE TABLE IF NOT EXISTS devices (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    device_identifier VARCHAR(150) NOT NULL,
    device_name VARCHAR(150) NOT NULL,
    device_model VARCHAR(100),
    android_version VARCHAR(50),
    app_version VARCHAR(50),
    api_key VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    assigned_user_id BIGINT,
    last_sync_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_devices_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_devices_user FOREIGN KEY (assigned_user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT uk_tenant_device UNIQUE (tenant_id, device_identifier)
);
CREATE INDEX idx_devices_tenant ON devices(tenant_id);
CREATE INDEX idx_devices_api_key ON devices(api_key);

CREATE TABLE IF NOT EXISTS call_events (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    device_id BIGINT,
    user_id BIGINT,
    customer_id BIGINT,
    phone_number VARCHAR(20) NOT NULL,
    call_type VARCHAR(30) NOT NULL,
    duration_seconds INT NOT NULL DEFAULT 0,
    call_timestamp DATETIME(6) NOT NULL,
    notes TEXT,
    followup_created BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_call_events_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_call_events_device FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE SET NULL,
    CONSTRAINT fk_call_events_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_call_events_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL
);
CREATE INDEX idx_call_events_tenant ON call_events(tenant_id);
CREATE INDEX idx_call_events_phone ON call_events(phone_number);
CREATE INDEX idx_call_events_timestamp ON call_events(call_timestamp);

CREATE TABLE IF NOT EXISTS automation_rules (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    trigger_type VARCHAR(100) NOT NULL,
    condition_json TEXT,
    action_type VARCHAR(100) NOT NULL,
    action_config_json TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_automation_rules_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
);
CREATE INDEX idx_automation_rules_tenant ON automation_rules(tenant_id);
CREATE INDEX idx_automation_rules_trigger ON automation_rules(trigger_type);

CREATE TABLE IF NOT EXISTS automation_executions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    rule_id BIGINT NOT NULL,
    trigger_event VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL,
    execution_log TEXT,
    executed_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_automation_exec_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_automation_exec_rule FOREIGN KEY (rule_id) REFERENCES automation_rules(id) ON DELETE CASCADE
);
CREATE INDEX idx_automation_exec_tenant ON automation_executions(tenant_id);
CREATE INDEX idx_automation_exec_rule ON automation_executions(rule_id);
