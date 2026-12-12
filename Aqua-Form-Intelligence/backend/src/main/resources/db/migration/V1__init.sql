CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE aquaculture_farms (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(120) NOT NULL,
    location VARCHAR(255),
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE farm_employees (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160),
    role_title VARCHAR(80),
    phone VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ponds (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    area_m2 DOUBLE PRECISION,
    depth_m DOUBLE PRECISION,
    volume_m3 DOUBLE PRECISION,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE tanks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    capacity_liters DOUBLE PRECISION,
    tank_type VARCHAR(60),
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE species (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    common_name VARCHAR(120) NOT NULL,
    scientific_name VARCHAR(160),
    type VARCHAR(40) NOT NULL,
    optimal_temp_min DOUBLE PRECISION,
    optimal_temp_max DOUBLE PRECISION,
    optimal_ph_min DOUBLE PRECISION,
    optimal_ph_max DOUBLE PRECISION,
    optimal_do_min DOUBLE PRECISION,
    notes TEXT
);

CREATE TABLE stocking_batches (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    pond_id UUID REFERENCES ponds(id) ON DELETE SET NULL,
    tank_id UUID REFERENCES tanks(id) ON DELETE SET NULL,
    species_id UUID NOT NULL REFERENCES species(id),
    batch_code VARCHAR(80) NOT NULL UNIQUE,
    quantity INTEGER NOT NULL,
    stocked_at DATE NOT NULL,
    expected_harvest_at DATE,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    initial_avg_weight_g DOUBLE PRECISION,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE fish_observations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    observer_name VARCHAR(120),
    behavior_notes TEXT,
    mortality_count INTEGER DEFAULT 0,
    health_status VARCHAR(40) NOT NULL DEFAULT 'NORMAL',
    image_path VARCHAR(500)
);

CREATE TABLE water_quality_sensors (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    pond_id UUID REFERENCES ponds(id) ON DELETE SET NULL,
    tank_id UUID REFERENCES tanks(id) ON DELETE SET NULL,
    device_id VARCHAR(120) NOT NULL UNIQUE,
    sensor_type VARCHAR(60) NOT NULL,
    unit VARCHAR(40),
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    auth_token_hash VARCHAR(255),
    last_seen_at TIMESTAMPTZ,
    installed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    simulated BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE water_quality_readings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    sensor_id UUID NOT NULL REFERENCES water_quality_sensors(id) ON DELETE CASCADE,
    pond_id UUID REFERENCES ponds(id) ON DELETE SET NULL,
    tank_id UUID REFERENCES tanks(id) ON DELETE SET NULL,
    metric VARCHAR(60) NOT NULL,
    value DOUBLE PRECISION NOT NULL,
    unit VARCHAR(40),
    recorded_at TIMESTAMPTZ NOT NULL,
    source VARCHAR(30) NOT NULL DEFAULT 'MQTT',
    simulated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_wq_readings_sensor_time ON water_quality_readings(sensor_id, recorded_at DESC);
CREATE INDEX idx_wq_readings_pond_time ON water_quality_readings(pond_id, recorded_at DESC);

CREATE TABLE water_quality_alerts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    pond_id UUID REFERENCES ponds(id) ON DELETE SET NULL,
    tank_id UUID REFERENCES tanks(id) ON DELETE SET NULL,
    sensor_id UUID REFERENCES water_quality_sensors(id) ON DELETE SET NULL,
    metric VARCHAR(60) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    reading_value DOUBLE PRECISION,
    threshold_info VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    simulated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ
);

CREATE TABLE feeding_schedules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    feed_type VARCHAR(120) NOT NULL,
    quantity_kg DOUBLE PRECISION NOT NULL,
    frequency_per_day INTEGER NOT NULL DEFAULT 1,
    scheduled_time TIME,
    instructions TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE feed_inventory (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    feed_name VARCHAR(120) NOT NULL,
    feed_type VARCHAR(80),
    quantity_kg DOUBLE PRECISION NOT NULL DEFAULT 0,
    reorder_level_kg DOUBLE PRECISION DEFAULT 0,
    unit_cost_per_kg DOUBLE PRECISION DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE feed_consumption (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    inventory_id UUID REFERENCES feed_inventory(id) ON DELETE SET NULL,
    fed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    quantity_kg DOUBLE PRECISION NOT NULL,
    notes TEXT
);

CREATE TABLE growth_measurements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    measured_at DATE NOT NULL,
    sample_size INTEGER,
    avg_weight_g DOUBLE PRECISION NOT NULL,
    avg_length_cm DOUBLE PRECISION,
    biomass_kg DOUBLE PRECISION,
    notes TEXT
);

CREATE TABLE harvest_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    harvested_at DATE NOT NULL,
    total_weight_kg DOUBLE PRECISION NOT NULL,
    total_count INTEGER,
    revenue_amount DOUBLE PRECISION DEFAULT 0,
    notes TEXT
);

CREATE TABLE equipment (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID NOT NULL REFERENCES aquaculture_farms(id) ON DELETE CASCADE,
    pond_id UUID REFERENCES ponds(id) ON DELETE SET NULL,
    tank_id UUID REFERENCES tanks(id) ON DELETE SET NULL,
    name VARCHAR(120) NOT NULL,
    equipment_type VARCHAR(60) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'OPERATIONAL',
    installed_at DATE,
    last_maintenance_at DATE,
    next_maintenance_at DATE,
    notes TEXT
);

CREATE TABLE equipment_telemetry (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    equipment_id UUID NOT NULL REFERENCES equipment(id) ON DELETE CASCADE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    metric VARCHAR(60) NOT NULL,
    value DOUBLE PRECISION NOT NULL,
    unit VARCHAR(40),
    simulated BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_equipment_tel_time ON equipment_telemetry(equipment_id, recorded_at DESC);

CREATE TABLE health_assessments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    observation_id UUID REFERENCES fish_observations(id) ON DELETE SET NULL,
    assessed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    assessor_name VARCHAR(120),
    label VARCHAR(120) NOT NULL,
    confidence DOUBLE PRECISION,
    risk_level VARCHAR(30),
    summary TEXT,
    recommendation TEXT,
    model_version VARCHAR(60),
    ai_generated BOOLEAN NOT NULL DEFAULT FALSE,
    reviewed_by VARCHAR(120),
    review_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW'
);

CREATE TABLE treatment_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    health_assessment_id UUID REFERENCES health_assessments(id) ON DELETE SET NULL,
    treated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    treatment_type VARCHAR(120) NOT NULL,
    medication VARCHAR(160),
    dosage VARCHAR(120),
    administered_by VARCHAR(120),
    notes TEXT,
    outcome VARCHAR(120)
);

CREATE TABLE production_forecasts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id UUID NOT NULL REFERENCES stocking_batches(id) ON DELETE CASCADE,
    forecast_type VARCHAR(60) NOT NULL,
    predicted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    target_date DATE,
    predicted_value DOUBLE PRECISION,
    confidence DOUBLE PRECISION,
    model_version VARCHAR(60),
    details TEXT
);

CREATE TABLE ai_prediction_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farm_id UUID REFERENCES aquaculture_farms(id) ON DELETE SET NULL,
    batch_id UUID REFERENCES stocking_batches(id) ON DELETE SET NULL,
    pond_id UUID REFERENCES ponds(id) ON DELETE SET NULL,
    prediction_type VARCHAR(80) NOT NULL,
    model_version VARCHAR(60),
    input_summary TEXT,
    output_summary TEXT,
    confidence DOUBLE PRECISION,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(120),
    action VARCHAR(120) NOT NULL,
    entity_type VARCHAR(120),
    entity_id VARCHAR(120),
    details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_audit_created ON audit_logs(created_at DESC);
