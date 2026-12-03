-- =====================================================================
-- 05_demo.sql  |  End-to-end walkthrough
-- =====================================================================
SET search_path = parking;

\echo '--- Park 3 vehicles ---'
SELECT * FROM fn_park_vehicle('TN37AB1234', 'CAR', 1);
SELECT * FROM fn_park_vehicle('TN37XY9999', 'MOTORCYCLE', 1);
SELECT * FROM fn_park_vehicle('TN66TR0001', 'TRUCK', 2);

\echo '--- Availability ---'
SELECT * FROM v_availability WHERE lot_id = 1 ORDER BY floor_number, spot_type;

\echo '--- Currently parked ---'
SELECT plate_number, vehicle_type, floor_number, spot_number FROM v_currently_parked;

\echo '--- Fee checks (CAR: 30 first hr, 20/extra hr, 250 cap) ---'
SELECT fn_calculate_fee(1,'CAR', now() - interval '30 minutes', now())  AS fee_30min,   -- 30
       fn_calculate_fee(1,'CAR', now() - interval '3 hours',    now())  AS fee_3h,      -- 70
       fn_calculate_fee(1,'CAR', now() - interval '12 hours',   now())  AS fee_12h,     -- 250 (cap)
       fn_calculate_fee(1,'CAR', now() - interval '26 hours',   now())  AS fee_26h;     -- 250 + 50

\echo '--- Checkout: pretend the car entered 3h ago ---'
UPDATE ticket SET entry_time = now() - interval '3 hours'
WHERE vehicle_id = (SELECT vehicle_id FROM vehicle WHERE plate_number='TN37AB1234');

-- NOTE: exit time is a few ms past exactly 3h, so the 4th hour has started => 30 + 3*20 = 90
SELECT fn_unpark_vehicle(
   (SELECT ticket_code FROM ticket t JOIN vehicle v USING (vehicle_id)
     WHERE v.plate_number='TN37AB1234' AND t.status='ACTIVE'),
   3, 'UPI') AS fee_charged;

\echo '--- Error case: double parking ---'
DO $$ BEGIN
  PERFORM fn_park_vehicle('TN37XY9999','MOTORCYCLE',1);
EXCEPTION WHEN OTHERS THEN RAISE NOTICE 'Expected error: %', SQLERRM;
END $$;

\echo '--- Revenue & occupancy ---'
SELECT * FROM v_daily_revenue;
SELECT * FROM v_occupancy;
