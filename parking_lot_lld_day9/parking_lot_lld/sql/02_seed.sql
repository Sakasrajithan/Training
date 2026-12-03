-- =====================================================================
-- 02_seed.sql  |  Sample lot: 2 floors, 2 gates, rates
-- =====================================================================
SET search_path = parking;

INSERT INTO parking_lot (name, address) VALUES ('City Center Parking', 'Pollachi Main Road, Tamil Nadu');

INSERT INTO floor (lot_id, floor_number) VALUES (1, 0), (1, 1);

INSERT INTO gate (lot_id, gate_type, label) VALUES
 (1,'ENTRY','ENTRY-1'), (1,'ENTRY','ENTRY-2'), (1,'EXIT','EXIT-1');

INSERT INTO vehicle_spot_compatibility VALUES
 ('MOTORCYCLE','MOTORCYCLE',1), ('MOTORCYCLE','COMPACT',2),
 ('CAR','COMPACT',1), ('CAR','EV',2), ('CAR','LARGE',3),
 ('TRUCK','LARGE',1);

-- Floor 0: 5 motorcycle (M1-M5), 5 compact (C1-C5), 2 large (L1-L2)
-- Floor 1: 5 compact (C1-C5), 2 EV (E1-E2), 1 large (L1)
INSERT INTO parking_spot (floor_id, spot_number, spot_type)
SELECT 1, 'M'||g, 'MOTORCYCLE'::spot_type FROM generate_series(1,5) g
UNION ALL SELECT 1, 'C'||g, 'COMPACT'::spot_type FROM generate_series(1,5) g
UNION ALL SELECT 1, 'L'||g, 'LARGE'   FROM generate_series(1,2) g
UNION ALL SELECT 2, 'C'||g, 'COMPACT'::spot_type FROM generate_series(1,5) g
UNION ALL SELECT 2, 'E'||g, 'EV'      FROM generate_series(1,2) g
UNION ALL SELECT 2, 'L1',   'LARGE'::spot_type;

INSERT INTO rate_card (lot_id, vehicle_type, first_hour_fee, extra_hour_fee, daily_cap) VALUES
 (1,'MOTORCYCLE', 10,  5, 60),
 (1,'CAR',        30, 20, 250),
 (1,'TRUCK',      60, 40, 500);
