-- =====================================================================
-- 04_views_reports.sql  |  Availability display board & reports
-- =====================================================================
SET search_path = parking;

-- Free spots per floor and spot type (the "display board")
CREATE OR REPLACE VIEW v_availability AS
SELECT f.lot_id, f.floor_number, s.spot_type,
       COUNT(*) FILTER (WHERE s.is_active
            AND NOT EXISTS (SELECT 1 FROM ticket t WHERE t.spot_id = s.spot_id AND t.status='ACTIVE')) AS free_spots,
       COUNT(*) AS total_spots
FROM parking_spot s JOIN floor f USING (floor_id)
GROUP BY f.lot_id, f.floor_number, s.spot_type;

-- Currently parked vehicles
CREATE OR REPLACE VIEW v_currently_parked AS
SELECT t.ticket_id, v.plate_number, v.vehicle_type, f.floor_number, s.spot_number,
       t.entry_time, now() - t.entry_time AS parked_for
FROM ticket t
JOIN vehicle v ON v.vehicle_id = t.vehicle_id
JOIN parking_spot s ON s.spot_id = t.spot_id
JOIN floor f ON f.floor_id = s.floor_id
WHERE t.status = 'ACTIVE';

-- Daily revenue by vehicle type
CREATE OR REPLACE VIEW v_daily_revenue AS
SELECT p.paid_at::date AS day, v.vehicle_type, COUNT(*) AS payments, SUM(p.amount) AS revenue
FROM payment p
JOIN ticket t ON t.ticket_id = p.ticket_id
JOIN vehicle v ON v.vehicle_id = t.vehicle_id
WHERE p.status = 'SUCCESS'
GROUP BY 1, 2 ORDER BY 1, 2;

-- Occupancy percentage per floor
CREATE OR REPLACE VIEW v_occupancy AS
SELECT lot_id, floor_number,
       SUM(total_spots) AS total, SUM(total_spots - free_spots) AS occupied,
       ROUND(100.0 * SUM(total_spots - free_spots) / NULLIF(SUM(total_spots),0), 1) AS occupancy_pct
FROM v_availability GROUP BY lot_id, floor_number ORDER BY floor_number;
