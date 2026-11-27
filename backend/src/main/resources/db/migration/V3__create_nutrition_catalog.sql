CREATE TABLE food_catalog_items (
    id UUID PRIMARY KEY,
    source_name VARCHAR(100) NOT NULL,
    source_code VARCHAR(100),
    source_version VARCHAR(50),
    category VARCHAR(100),
    name VARCHAR(255) NOT NULL,
    weight_g NUMERIC(8,2),
    household_measure VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,

    CONSTRAINT ck_food_catalog_weight
        CHECK (weight_g IS NULL OR weight_g > 0),
    CONSTRAINT uk_food_catalog_source_code
        UNIQUE (source_name, source_code)
);

CREATE TABLE food_catalog_snapshots (
    id UUID PRIMARY KEY,
    catalog_item_id UUID NOT NULL,
    effective_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    energy_kcal NUMERIC(10,2),
    protein_g NUMERIC(10,2),
    carbohydrate_g NUMERIC(10,2),
    fat_g NUMERIC(10,2),
    fiber_g NUMERIC(10,2),
    sodium_mg NUMERIC(10,2),
    source_reference VARCHAR(255),

    CONSTRAINT fk_food_catalog_snapshot_item FOREIGN KEY (catalog_item_id)
        REFERENCES food_catalog_items (id) ON DELETE RESTRICT,
    CONSTRAINT ck_food_snapshot_energy CHECK (energy_kcal IS NULL OR energy_kcal >= 0),
    CONSTRAINT ck_food_snapshot_protein CHECK (protein_g IS NULL OR protein_g >= 0),
    CONSTRAINT ck_food_snapshot_carbohydrate CHECK (carbohydrate_g IS NULL OR carbohydrate_g >= 0),
    CONSTRAINT ck_food_snapshot_fat CHECK (fat_g IS NULL OR fat_g >= 0),
    CONSTRAINT ck_food_snapshot_fiber CHECK (fiber_g IS NULL OR fiber_g >= 0),
    CONSTRAINT ck_food_snapshot_sodium CHECK (sodium_mg IS NULL OR sodium_mg >= 0)
);

CREATE INDEX ix_food_catalog_name ON food_catalog_items (name);
CREATE INDEX ix_food_catalog_active ON food_catalog_items (active);
CREATE INDEX ix_food_catalog_snapshots_item_effective
    ON food_catalog_snapshots (catalog_item_id, effective_at DESC);
