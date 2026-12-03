#!/usr/bin/env bash
# Usage: ./run_all.sh <database_name>   (database must already exist)
set -e
DB=${1:?"usage: $0 <database_name>"}
for f in 01_schema.sql 02_seed.sql 03_functions.sql 04_views_reports.sql 05_demo.sql; do
  echo ">>> $f"; psql -v ON_ERROR_STOP=1 -d "$DB" -f "$f"
done
