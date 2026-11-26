CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    normalized_email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    timezone VARCHAR(100) NOT NULL DEFAULT 'America/Sao_Paulo',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,

    CONSTRAINT uk_users_normalized_email UNIQUE (normalized_email),
    CONSTRAINT ck_users_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT ck_users_status CHECK (
        status IN ('PENDING_CONFIRMATION', 'CONFIRMED', 'LOCKED', 'DELETED')
    )
);

CREATE TABLE personal_data (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    gender VARCHAR(50),
    calculation_sex VARCHAR(20),
    weight_kg NUMERIC(5,2),
    height_cm NUMERIC(5,2),
    birth_date DATE,
    body_fat_percentage NUMERIC(5,2),
    practices_activity BOOLEAN,
    activity_intensity VARCHAR(30),
    energy_formula VARCHAR(50),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_personal_data_user UNIQUE (user_id),
    CONSTRAINT fk_personal_data_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_personal_data_weight
        CHECK (weight_kg IS NULL OR weight_kg > 0),
    CONSTRAINT ck_personal_data_height
        CHECK (height_cm IS NULL OR height_cm > 0),
    CONSTRAINT ck_personal_data_body_fat
        CHECK (body_fat_percentage IS NULL
            OR body_fat_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_personal_data_calculation_sex
        CHECK (calculation_sex IS NULL
            OR calculation_sex IN ('MALE', 'FEMALE')),
    CONSTRAINT ck_personal_data_activity_intensity
        CHECK (activity_intensity IS NULL
            OR activity_intensity IN (
                'SEDENTARY', 'LIGHT', 'MODERATE', 'ACTIVE', 'VERY_ACTIVE'
            )),
    CONSTRAINT ck_personal_data_birth_date
        CHECK (birth_date IS NULL OR birth_date <= CURRENT_DATE)
);

CREATE TABLE email_confirmation_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_email_confirmation_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_email_confirmation_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE password_reset_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    requested_ip INET,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_password_reset_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE login_attempts (
    id UUID PRIMARY KEY,
    ip_address INET NOT NULL,
    normalized_email VARCHAR(320),
    succeeded BOOLEAN NOT NULL,
    failure_reason VARCHAR(50),
    attempted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE blocked_ips (
    ip_address INET PRIMARY KEY,
    blocked_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    reason VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT ck_blocked_ip_expiration
        CHECK (expires_at > blocked_at)
);

CREATE INDEX ix_users_status ON users (status);

CREATE INDEX ix_personal_data_user ON personal_data (user_id);

CREATE INDEX ix_email_confirmation_user_created
    ON email_confirmation_tokens (user_id, created_at DESC);

CREATE INDEX ix_email_confirmation_expiration
    ON email_confirmation_tokens (expires_at);

CREATE INDEX ix_password_reset_user_created
    ON password_reset_tokens (user_id, created_at DESC);

CREATE INDEX ix_password_reset_expiration
    ON password_reset_tokens (expires_at);

CREATE INDEX ix_login_attempt_ip_time
    ON login_attempts (ip_address, attempted_at DESC);

CREATE INDEX ix_login_attempt_email_time
    ON login_attempts (normalized_email, attempted_at DESC);

CREATE INDEX ix_blocked_ip_active_expiration
    ON blocked_ips (active, expires_at);
