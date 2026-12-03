-- =====================================================================
-- 03_functions.sql  |  Business logic: park, calculate fee, unpark
-- =====================================================================
SET search_path = parking;

-- ---------- Fee calculation ----------
-- First hour flat, every started extra hour charged, capped per 24h block.
CREATE OR REPLACE FUNCTION fn_calculate_fee(
    p_lot_id INT, p_vtype vehicle_type,
    p_entry TIMESTAMPTZ, p_exit TIMESTAMPTZ
) RETURNS NUMERIC AS $$
DECLARE
    r        rate_card%ROWTYPE;
    mins     INT;
    days     INT;
    rem_mins INT;
    rem_fee  NUMERIC;
BEGIN
    SELECT * INTO r FROM rate_card WHERE lot_id = p_lot_id AND vehicle_type = p_vtype;
    IF NOT FOUND THEN RAISE EXCEPTION 'No rate card for % in lot %', p_vtype, p_lot_id; END IF;

    mins     := GREATEST(1, CEIL(EXTRACT(EPOCH FROM (p_exit - p_entry)) / 60.0)::INT);
    days     := mins / 1440;
    rem_mins := mins % 1440;

    IF rem_mins = 0 THEN
        rem_fee := 0;
    ELSE
        rem_fee := LEAST(r.daily_cap,
                         r.first_hour_fee + GREATEST(0, CEIL((rem_mins - 60) / 60.0)) * r.extra_hour_fee);
    END IF;
    RETURN days * r.daily_cap + rem_fee;
END $$ LANGUAGE plpgsql STABLE;

-- ---------- Park a vehicle ----------
-- Picks the best-priority free compatible spot, lowest floor first.
-- FOR UPDATE SKIP LOCKED => concurrent entry gates never fight over a spot.
CREATE OR REPLACE FUNCTION fn_park_vehicle(
    p_plate VARCHAR, p_vtype vehicle_type, p_entry_gate_id INT
) RETURNS TABLE (ticket_id BIGINT, ticket_code UUID, floor_number INT, spot_number VARCHAR) AS $$
DECLARE
    v_vehicle_id INT;
    v_lot_id     INT;
    v_spot_id    INT;
    v_ticket_id  BIGINT;
    v_code       UUID;
BEGIN
    SELECT lot_id INTO v_lot_id FROM gate WHERE gate_id = p_entry_gate_id AND gate_type = 'ENTRY';
    IF v_lot_id IS NULL THEN RAISE EXCEPTION 'Invalid entry gate %', p_entry_gate_id; END IF;

    INSERT INTO vehicle (plate_number, vehicle_type) VALUES (p_plate, p_vtype)
    ON CONFLICT (plate_number) DO UPDATE SET vehicle_type = EXCLUDED.vehicle_type
    RETURNING vehicle_id INTO v_vehicle_id;

    IF EXISTS (SELECT 1 FROM ticket t WHERE t.vehicle_id = v_vehicle_id AND t.status = 'ACTIVE') THEN
        RAISE EXCEPTION 'Vehicle % is already parked', p_plate;
    END IF;

    SELECT s.spot_id INTO v_spot_id
    FROM parking_spot s
    JOIN floor f ON f.floor_id = s.floor_id AND f.lot_id = v_lot_id
    JOIN vehicle_spot_compatibility c ON c.spot_type = s.spot_type AND c.vehicle_type = p_vtype
    WHERE s.is_active
      AND NOT EXISTS (SELECT 1 FROM ticket t WHERE t.spot_id = s.spot_id AND t.status = 'ACTIVE')
    ORDER BY c.priority, f.floor_number, s.spot_number
    LIMIT 1
    FOR UPDATE OF s SKIP LOCKED;

    IF v_spot_id IS NULL THEN RAISE EXCEPTION 'Parking lot full for %', p_vtype; END IF;

    INSERT INTO ticket (vehicle_id, spot_id, entry_gate_id)
    VALUES (v_vehicle_id, v_spot_id, p_entry_gate_id)
    RETURNING ticket.ticket_id, ticket.ticket_code INTO v_ticket_id, v_code;

    RETURN QUERY
    SELECT v_ticket_id, v_code, f.floor_number, s.spot_number
    FROM parking_spot s JOIN floor f USING (floor_id) WHERE s.spot_id = v_spot_id;
END $$ LANGUAGE plpgsql;

-- ---------- Unpark / checkout ----------
CREATE OR REPLACE FUNCTION fn_unpark_vehicle(
    p_ticket_code UUID, p_exit_gate_id INT, p_method pay_method,
    p_lost BOOLEAN DEFAULT FALSE,
    p_exit_time TIMESTAMPTZ DEFAULT now()          -- overridable for testing
) RETURNS NUMERIC AS $$
DECLARE
    t      ticket%ROWTYPE;
    v_type vehicle_type;
    v_lot  INT;
    v_fee  NUMERIC;
BEGIN
    SELECT * INTO t FROM ticket WHERE ticket_code = p_ticket_code FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Ticket not found'; END IF;
    IF t.status <> 'ACTIVE' THEN RAISE EXCEPTION 'Ticket already closed (%)', t.status; END IF;

    PERFORM 1 FROM gate WHERE gate_id = p_exit_gate_id AND gate_type = 'EXIT';
    IF NOT FOUND THEN RAISE EXCEPTION 'Invalid exit gate %', p_exit_gate_id; END IF;

    SELECT v.vehicle_type, f.lot_id INTO v_type, v_lot
    FROM vehicle v, parking_spot s JOIN floor f USING (floor_id)
    WHERE v.vehicle_id = t.vehicle_id AND s.spot_id = t.spot_id;

    v_fee := fn_calculate_fee(v_lot, v_type, t.entry_time, p_exit_time);
    IF p_lost THEN
        v_fee := v_fee + (SELECT lost_ticket_fee FROM rate_card WHERE lot_id = v_lot AND vehicle_type = v_type);
    END IF;

    INSERT INTO payment (ticket_id, amount, method) VALUES (t.ticket_id, v_fee, p_method);
    UPDATE ticket SET exit_time = p_exit_time, exit_gate_id = p_exit_gate_id,
                      status = CASE WHEN p_lost THEN 'LOST'::ticket_status ELSE 'PAID' END
    WHERE ticket_id = t.ticket_id;
    RETURN v_fee;
END $$ LANGUAGE plpgsql;
