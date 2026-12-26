CREATE TABLE users (
    id UUID NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    is_premium BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE children (
    id UUID NOT NULL,
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(50) NOT NULL,
    date_of_birth DATE NOT NULL,
    photo_url VARCHAR(500),
    CONSTRAINT pk_children PRIMARY KEY (id),
    CONSTRAINT fk_children_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_children_user_id ON children (user_id);

CREATE TABLE growth_records (
    id UUID NOT NULL,
    child_id UUID NOT NULL,
    measurement_date DATE NOT NULL,
    age_in_months INTEGER NOT NULL,
    weight_kg NUMERIC(5, 2) NOT NULL,
    height_cm NUMERIC(5, 2) NOT NULL,
    head_circumference_cm NUMERIC(5, 2),
    weight_for_age_z_score NUMERIC(5, 2),
    weight_for_age_status VARCHAR(50),
    height_for_age_z_score NUMERIC(5, 2),
    height_for_age_status VARCHAR(50),
    notes VARCHAR(500),
    CONSTRAINT pk_growth_records PRIMARY KEY (id),
    CONSTRAINT fk_growth_records_child FOREIGN KEY (child_id) REFERENCES children (id) ON DELETE CASCADE
);

CREATE INDEX idx_growth_records_child_id ON growth_records (child_id);

CREATE TABLE child_vaccine_schedules (
    id UUID NOT NULL,
    child_id UUID NOT NULL,
    vaccine_name VARCHAR(255) NOT NULL,
    recommende_age_in_months INTEGER NOT NULL,
    due_date DATE NOT NULL,
    administered_date DATE,
    status VARCHAR(50) NOT NULL,
    clinic_name VARCHAR(255),
    batch_number VARCHAR(255),
    notes VARCHAR(500),
    CONSTRAINT pk_child_vaccine_schedules PRIMARY KEY (id),
    CONSTRAINT fk_child_vaccine_schedules_child FOREIGN KEY (child_id) REFERENCES children (id) ON DELETE CASCADE
);

CREATE INDEX idx_child_vaccine_schedules_child_id ON child_vaccine_schedules (child_id);

CREATE TABLE subscription_orders (
    id UUID NOT NULL,
    user_id UUID NOT NULL,
    order_id VARCHAR(255) NOT NULL,
    gross_amount BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    payment_type VARCHAR(100),
    snap_token VARCHAR(500),
    snap_redirect_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    paid_at TIMESTAMP,
    CONSTRAINT pk_subscription_orders PRIMARY KEY (id),
    CONSTRAINT uq_subscription_orders_order_id UNIQUE (order_id),
    CONSTRAINT fk_subscription_orders_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_subscription_orders_user_id ON subscription_orders (user_id);
