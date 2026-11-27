CREATE TABLE meal_consumptions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    consumption_date DATE NOT NULL,
    meal_type VARCHAR(30) NOT NULL,
    planned_meal_id UUID,
    consumed_at TIMESTAMPTZ,
    confirmed_at TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    notes VARCHAR(255),
    deleted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_meal_consumption_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_meal_consumption_planned_meal FOREIGN KEY (planned_meal_id)
        REFERENCES planned_meals (id) ON DELETE SET NULL,
    CONSTRAINT ck_meal_consumption_type CHECK (
        meal_type IN (
            'BREAKFAST', 'MORNING_SNACK', 'LUNCH',
            'AFTERNOON_SNACK', 'DINNER', 'SUPPER'
        )
    ),
    CONSTRAINT ck_meal_consumption_status CHECK (
        status IN ('PENDING', 'CONFIRMED', 'CANCELED')
    ),
    CONSTRAINT ck_meal_consumption_confirmation CHECK (
        confirmed_at IS NULL OR status = 'CONFIRMED'
    )
);

CREATE TABLE meal_consumption_items (
    id UUID PRIMARY KEY,
    consumption_id UUID NOT NULL,
    catalog_item_id UUID,
    snapshot_id UUID,
    food_name_snapshot VARCHAR(255) NOT NULL,
    quantity NUMERIC(10,2) NOT NULL,
    quantity_unit VARCHAR(50) NOT NULL,
    household_measure VARCHAR(255),
    weight_g_snapshot NUMERIC(8,2),
    energy_kcal_snapshot NUMERIC(10,2),
    protein_g_snapshot NUMERIC(10,2),
    carbohydrate_g_snapshot NUMERIC(10,2),
    fat_g_snapshot NUMERIC(10,2),
    fiber_g_snapshot NUMERIC(10,2),
    sodium_mg_snapshot NUMERIC(10,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_consumption_item_consumption FOREIGN KEY (consumption_id)
        REFERENCES meal_consumptions (id) ON DELETE CASCADE,
    CONSTRAINT fk_consumption_item_catalog FOREIGN KEY (catalog_item_id)
        REFERENCES food_catalog_items (id) ON DELETE SET NULL,
    CONSTRAINT fk_consumption_item_snapshot FOREIGN KEY (snapshot_id)
        REFERENCES food_catalog_snapshots (id) ON DELETE SET NULL,
    CONSTRAINT ck_consumption_item_quantity CHECK (quantity > 0),
    CONSTRAINT ck_consumption_item_unit CHECK (
        quantity_unit IN ('GRAM', 'MILLILITER', 'UNIT', 'HOUSEHOLD_PORTION')
    ),
    CONSTRAINT ck_consumption_weight_snapshot CHECK (weight_g_snapshot IS NULL OR weight_g_snapshot > 0),
    CONSTRAINT ck_consumption_nutrients CHECK (
        (energy_kcal_snapshot IS NULL OR energy_kcal_snapshot >= 0)
        AND (protein_g_snapshot IS NULL OR protein_g_snapshot >= 0)
        AND (carbohydrate_g_snapshot IS NULL OR carbohydrate_g_snapshot >= 0)
        AND (fat_g_snapshot IS NULL OR fat_g_snapshot >= 0)
        AND (fiber_g_snapshot IS NULL OR fiber_g_snapshot >= 0)
        AND (sodium_mg_snapshot IS NULL OR sodium_mg_snapshot >= 0)
    )
);

CREATE UNIQUE INDEX uk_meal_consumption_user_date_type
    ON meal_consumptions (user_id, consumption_date, meal_type)
    WHERE deleted_at IS NULL;
CREATE INDEX ix_meal_consumption_user_date
    ON meal_consumptions (user_id, consumption_date DESC);
CREATE INDEX ix_meal_consumption_status
    ON meal_consumptions (status, consumption_date);
CREATE INDEX ix_meal_consumption_item_consumption
    ON meal_consumption_items (consumption_id);
