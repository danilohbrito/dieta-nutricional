CREATE TABLE meal_plans (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    valid_from DATE,
    valid_until DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,

    CONSTRAINT fk_meal_plan_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_meal_plan_validity CHECK (
        valid_from IS NULL OR valid_until IS NULL OR valid_until >= valid_from
    )
);

CREATE TABLE planned_meals (
    id UUID PRIMARY KEY,
    meal_plan_id UUID NOT NULL,
    meal_type VARCHAR(30) NOT NULL,
    scheduled_time TIME NOT NULL,
    position INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_planned_meal_plan FOREIGN KEY (meal_plan_id)
        REFERENCES meal_plans (id) ON DELETE CASCADE,
    CONSTRAINT ck_planned_meal_type CHECK (
        meal_type IN (
            'BREAKFAST', 'MORNING_SNACK', 'LUNCH',
            'AFTERNOON_SNACK', 'DINNER', 'SUPPER'
        )
    ),
    CONSTRAINT ck_planned_meal_position CHECK (position > 0),
    CONSTRAINT uk_planned_meal_plan_time UNIQUE (meal_plan_id, meal_type, scheduled_time)
);

CREATE TABLE planned_meal_items (
    id UUID PRIMARY KEY,
    planned_meal_id UUID NOT NULL,
    catalog_item_id UUID NOT NULL,
    quantity NUMERIC(10,2) NOT NULL,
    quantity_unit VARCHAR(50) NOT NULL,
    household_measure VARCHAR(255),
    position INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_planned_item_meal FOREIGN KEY (planned_meal_id)
        REFERENCES planned_meals (id) ON DELETE CASCADE,
    CONSTRAINT fk_planned_item_catalog FOREIGN KEY (catalog_item_id)
        REFERENCES food_catalog_items (id) ON DELETE RESTRICT,
    CONSTRAINT ck_planned_item_quantity CHECK (quantity > 0),
    CONSTRAINT ck_planned_item_position CHECK (position > 0),
    CONSTRAINT ck_planned_item_unit CHECK (
        quantity_unit IN ('GRAM', 'MILLILITER', 'UNIT', 'HOUSEHOLD_PORTION')
    ),
    CONSTRAINT uk_planned_meal_item_position UNIQUE (planned_meal_id, position)
);

CREATE INDEX ix_meal_plan_user_active ON meal_plans (user_id, active);
CREATE INDEX ix_planned_meal_plan ON planned_meals (meal_plan_id);
CREATE INDEX ix_planned_meal_item_meal ON planned_meal_items (planned_meal_id);
CREATE INDEX ix_planned_meal_item_catalog ON planned_meal_items (catalog_item_id);
