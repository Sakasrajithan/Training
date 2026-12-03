-- =====================================================================
-- Parking Lot LLD  |  01_schema.sql  |  PostgreSQL 13+
-- Entities: lot, floor, spot, vehicle, gate, ticket, payment, rate card
-- =====================================================================
DROP SCHEMA IF EXISTS parking CASCADE;
CREATE SCHEMA parking;
SET search_path = parking;

-- ---------- Enumerations ----------
CREATE TYPE vehicle_type  AS ENUM ('MOTORCYCLE', 'CAR', 'TRUCK');
CREATE TYPE spot_type     AS ENUM ('MOTORCYCLE', 'COMPACT', 'LARGE', 'EV');
CREATE TYPE ticket_status AS ENUM ('ACTIVE', 'PAID', 'LOST');
CREATE TYPE pay_method    AS ENUM ('CASH', 'CARD', 'UPI');
CREATE TYPE pay_status    AS ENUM ('PENDING', 'SUCCESS', 'FAILED');
CREATE TYPE gate_type     AS ENUM ('ENTRY', 'EXIT');

-- ---------- Physical structure ----------
CREATE TABLE parking_lot (
    lot_id   SERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    address  VARCHAR(255)
);

CREATE TABLE floor (
    floor_id     SERIAL PRIMARY KEY,
    lot_id       INT NOT NULL REFERENCES parking_lot(lot_id) ON DELETE CASCADE,
    floor_number INT NOT NULL,
    UNIQUE (lot_id, floor_number)
);

CREATE TABLE gate (
    gate_id   SERIAL PRIMARY KEY,
    lot_id    INT NOT NULL REFERENCES parking_lot(lot_id) ON DELETE CASCADE,
    gate_type gate_type NOT NULL,
    label     VARCHAR(30) NOT NULL,
    UNIQUE (lot_id, label)
);

CREATE TABLE parking_spot (
    spot_id     SERIAL PRIMARY KEY,
    floor_id    INT NOT NULL REFERENCES floor(floor_id) ON DELETE CASCADE,
    spot_number VARCHAR(10) NOT NULL,
    spot_type   spot_type NOT NULL,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,   -- FALSE = under maintenance
    UNIQUE (floor_id, spot_number)
);
CREATE INDEX idx_spot_type_active ON parking_spot (spot_type, is_active);

-- Which vehicle type may use which spot type; priority 1 = best fit.
-- Lets a CAR fall back to a LARGE spot when COMPACT spots are full.
CREATE TABLE vehicle_spot_compatibility (
    vehicle_type vehicle_type NOT NULL,
    spot_type    spot_type    NOT NULL,
    priority     INT NOT NULL CHECK (priority > 0),
    PRIMARY KEY (vehicle_type, spot_type)
);

-- ---------- Pricing ----------
CREATE TABLE rate_card (
    rate_id         SERIAL PRIMARY KEY,
    lot_id          INT NOT NULL REFERENCES parking_lot(lot_id) ON DELETE CASCADE,
    vehicle_type    vehicle_type NOT NULL,
    first_hour_fee  NUMERIC(8,2) NOT NULL CHECK (first_hour_fee >= 0),
    extra_hour_fee  NUMERIC(8,2) NOT NULL CHECK (extra_hour_fee >= 0),
    daily_cap       NUMERIC(8,2) NOT NULL CHECK (daily_cap >= 0),
    lost_ticket_fee NUMERIC(8,2) NOT NULL DEFAULT 500,
    UNIQUE (lot_id, vehicle_type)
);

-- ---------- Transactions ----------
CREATE TABLE vehicle (
    vehicle_id   SERIAL PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type vehicle_type NOT NULL
);

CREATE TABLE ticket (
    ticket_id     BIGSERIAL PRIMARY KEY,
    ticket_code   UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    vehicle_id    INT NOT NULL REFERENCES vehicle(vehicle_id),
    spot_id       INT NOT NULL REFERENCES parking_spot(spot_id),
    entry_gate_id INT NOT NULL REFERENCES gate(gate_id),
    exit_gate_id  INT REFERENCES gate(gate_id),
    entry_time    TIMESTAMPTZ NOT NULL DEFAULT now(),
    exit_time     TIMESTAMPTZ,
    status        ticket_status NOT NULL DEFAULT 'ACTIVE',
    CHECK (exit_time IS NULL OR exit_time >= entry_time)
);
-- Concurrency guards enforced by the database itself:
CREATE UNIQUE INDEX uq_active_ticket_per_spot
    ON ticket (spot_id)    WHERE status = 'ACTIVE';   -- a spot hosts one vehicle
CREATE UNIQUE INDEX uq_active_ticket_per_vehicle
    ON ticket (vehicle_id) WHERE status = 'ACTIVE';   -- a vehicle parks once
CREATE INDEX idx_ticket_entry_time ON ticket (entry_time);

CREATE TABLE payment (
    payment_id SERIAL PRIMARY KEY,
    ticket_id  BIGINT NOT NULL REFERENCES ticket(ticket_id),
    amount     NUMERIC(10,2) NOT NULL CHECK (amount >= 0),
    method     pay_method NOT NULL,
    status     pay_status NOT NULL DEFAULT 'SUCCESS',
    paid_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
