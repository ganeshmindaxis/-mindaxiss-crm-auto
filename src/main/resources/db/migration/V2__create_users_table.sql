
CREATE TABLE users (

    id BIGINT NOT NULL AUTO_INCREMENT,

    tenant_id BIGINT NOT NULL,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100),

    email VARCHAR(150) NOT NULL,

    password VARCHAR(255) NOT NULL,

    phone VARCHAR(20),

    role VARCHAR(30) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',

    created_at DATETIME(6) NOT NULL,

    updated_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uk_users_tenant_email
        UNIQUE (tenant_id, email),

    CONSTRAINT fk_users_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES tenants(id)
        ON DELETE RESTRICT

);

CREATE INDEX idx_users_tenant_id
ON users(tenant_id);

CREATE INDEX idx_users_status
ON users(status);
