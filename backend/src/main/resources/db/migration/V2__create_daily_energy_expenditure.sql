CREATE TABLE daily_energy_expenditure (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    expenditure_date DATE NOT NULL,
    weight_kg NUMERIC(5,2),
    height_cm NUMERIC(5,2),
    birth_date DATE,
    calculation_sex VARCHAR(20),
    calculation_mode VARCHAR(10) NOT NULL,
    activity_intensity VARCHAR(30),
    activity_factor NUMERIC(5,3),
    activity_calories NUMERIC(12,2),
    basal_calories NUMERIC(12,2),
    total_calories NUMERIC(12,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_daily_energy_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT uk_daily_energy_user_date UNIQUE (user_id, expenditure_date),
    CONSTRAINT ck_daily_energy_weight CHECK (weight_kg IS NULL OR weight_kg > 0),
    CONSTRAINT ck_daily_energy_height CHECK (height_cm IS NULL OR height_cm > 0),
    CONSTRAINT ck_daily_energy_birth_date CHECK (birth_date IS NULL OR birth_date <= expenditure_date),
    CONSTRAINT ck_daily_energy_sex CHECK (calculation_sex IS NULL OR calculation_sex IN ('MALE', 'FEMALE')),
    CONSTRAINT ck_daily_energy_mode CHECK (
        (calculation_mode = 'FACTOR' AND activity_factor IS NOT NULL AND activity_factor > 0
            AND activity_calories IS NULL)
        OR (calculation_mode = 'MANUAL' AND activity_intensity IS NULL AND activity_factor IS NULL)
    ),
    CONSTRAINT ck_daily_energy_intensity CHECK (activity_intensity IS NULL OR activity_intensity IN (
        'SEDENTARY', 'LIGHT', 'MODERATE', 'ACTIVE', 'VERY_ACTIVE'
    )),
    CONSTRAINT ck_daily_energy_activity_calories CHECK (activity_calories IS NULL OR activity_calories >= 0),
    CONSTRAINT ck_daily_energy_basal CHECK (basal_calories IS NULL OR basal_calories >= 0),
    CONSTRAINT ck_daily_energy_total CHECK (total_calories IS NULL OR total_calories >= 0),
    CONSTRAINT ck_daily_energy_complete CHECK (
        total_calories IS NULL OR (basal_calories IS NOT NULL
            AND (calculation_mode = 'FACTOR' OR activity_calories IS NOT NULL))
    )
);