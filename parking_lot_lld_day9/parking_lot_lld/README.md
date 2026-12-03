# Parking Lot — Low Level Design (SQL)

Database-centric LLD for a multi-floor parking lot. Tested on **PostgreSQL 16** (works on 13+).

## 1. Requirements
- Multiple floors, multiple entry/exit gates.
- Spot types: Motorcycle, Compact, Large, EV. Vehicle types: Motorcycle, Car, Truck.
- Vehicle gets the best-fit free spot (with fallback, e.g. Car -> EV -> Large); lowest floor first.
- Ticket issued on entry; fee calculated on exit; payment recorded (Cash / Card / UPI).
- Lost-ticket handling, spots under maintenance, live availability board, revenue reports.
- Safe under concurrency: two gates must never assign the same spot.

## 2. Entities (ER overview)
```
parking_lot 1──* floor 1──* parking_spot
parking_lot 1──* gate (ENTRY/EXIT)
parking_lot 1──* rate_card (per vehicle type)
vehicle_spot_compatibility (vehicle_type, spot_type, priority)
vehicle 1──* ticket *──1 parking_spot
ticket *──1 gate (entry), *──0..1 gate (exit)
ticket 1──* payment
```

## 3. Files (run in order)
| File | Purpose |
|---|---|
| `sql/01_schema.sql` | Schema, enums, constraints, indexes |
| `sql/02_seed.sql` | Sample lot: 2 floors, 20 spots, 3 gates, rates |
| `sql/03_functions.sql` | `fn_park_vehicle`, `fn_unpark_vehicle`, `fn_calculate_fee` |
| `sql/04_views_reports.sql` | `v_availability`, `v_currently_parked`, `v_daily_revenue`, `v_occupancy` |
| `sql/05_demo.sql` | End-to-end demo with error case |
| `sql/run_all.sh` | Runs everything: `createdb parkdb && ./run_all.sh parkdb` |

## 4. Key design decisions
1. **Spot allocation** — `vehicle_spot_compatibility.priority` encodes best fit; query orders by `priority, floor, spot_number`.
2. **Concurrency** — `FOR UPDATE SKIP LOCKED` skips spots another gate is claiming, plus partial unique index
   `uq_active_ticket_per_spot (spot_id) WHERE status='ACTIVE'` as a hard safety net.
3. **One active ticket per vehicle** — partial unique index `uq_active_ticket_per_vehicle`.
4. **Pricing as data** — `rate_card` per lot/vehicle type; change prices without touching code.
   Rule: first hour flat, each started extra hour charged, capped per 24h block.
   Example (Car: 30 / 20 / cap 250): 30 min = 30, 3 h = 70, 12 h = 250, 26 h = 250 + 50 = 300.
5. **Availability is derived**, not stored (no counters to drift out of sync).
6. **Enums** keep domain values valid; `is_active` takes a spot out of service.

## 5. Usage
```sql
SELECT * FROM parking.fn_park_vehicle('TN37AB1234','CAR', 1);          -- entry gate 1 -> ticket + spot
SELECT parking.fn_unpark_vehicle('<ticket_code>', 3, 'UPI');            -- exit gate 3 -> fee
SELECT parking.fn_unpark_vehicle('<ticket_code>', 3, 'CASH', TRUE);     -- lost ticket (+ penalty)
SELECT * FROM parking.v_availability;
```

## 6. OOP mapping (if implementing in code)
`ParkingLot`, `Floor`, `ParkingSpot`(subtypes by `spot_type`), `Vehicle`, `Ticket`, `Gate`, `Payment`;
Strategy pattern for **spot allocation** and **pricing**; `TicketService`/`PaymentService` mirror the two functions.

## 7. Possible extensions
Monthly passes, reservations, dynamic/peak pricing, EV charging sessions, audit log, partitioning `ticket` by month.
