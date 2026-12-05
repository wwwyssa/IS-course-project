#!/bin/sh
set -eu
script_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/public_schema.sql"
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/db_checks.sql"
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/payments.sql"
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/bans.sql"
sh "$script_dir/concurrency.sh"
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/procedures.sql"
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/medical.sql"
psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium -f "$script_dir/srs_tables.sql"
echo "All database checks passed."
