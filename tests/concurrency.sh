#!/bin/sh
set -eu

sql() {
    psql -X -q -A -t -v ON_ERROR_STOP=1 -v VERBOSITY=verbose -U "$POSTGRES_USER" -d sanatorium -c "$1"
}

room_id=$(sql "INSERT INTO booking.rooms(category_id,room_number) VALUES (1,'TEST-RACE-$$') RETURNING room_id")
case "$room_id" in ''|*[!0-9]*) echo "Invalid test room id" >&2; exit 1;; esac
tmpdir=$(mktemp -d /tmp/sanatorium-concurrency.XXXXXX)
cleanup() {
    sql "DELETE FROM payment.payments WHERE booking_id IN (SELECT booking_id FROM booking.bookings WHERE room_id=$room_id);" >/dev/null
    sql "DELETE FROM booking.bookings WHERE room_id=$room_id; DELETE FROM booking.rooms WHERE room_id=$room_id;" >/dev/null
    case "$tmpdir" in /tmp/sanatorium-concurrency.*) rm -rf "$tmpdir";; esac
}
trap cleanup EXIT

insert="INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount) VALUES (1,$room_id,'2099-06-01','2099-06-07',1500,9000);"
(
    psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium >"$tmpdir/first.out" 2>"$tmpdir/first.err" <<SQL
BEGIN;
$insert
\echo FIRST_INSERTED
SELECT pg_sleep(1);
COMMIT;
SQL
) &
first_pid=$!
attempt=0
until grep -q FIRST_INSERTED "$tmpdir/first.out"; do
    attempt=$((attempt + 1))
    if [ "$attempt" -gt 100 ]; then
        cat "$tmpdir/first.err" >&2
        echo "First transaction did not reach the insertion" >&2
        exit 1
    fi
    sleep 0.05
done

if sql "BEGIN; $insert COMMIT;" >"$tmpdir/second.out" 2>"$tmpdir/second.err"; then
    wait "$first_pid"
    echo "FAIL: two overlapping bookings were committed" >&2
    exit 1
fi
wait "$first_pid"
if ! grep -q 23P01 "$tmpdir/second.err"; then
    cat "$tmpdir/second.err" >&2
    echo "The second transaction failed for an unexpected reason" >&2
    exit 1
fi
count=$(sql "SELECT COUNT(*) FROM booking.bookings WHERE room_id=$room_id")
if [ "$count" != 1 ]; then
    echo "Expected one committed booking, got $count" >&2
    exit 1
fi
echo "Concurrent overlap: exactly one transaction committed, the second received 23P01: OK"

booking_id=$(sql "INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount) VALUES (1,$room_id,'2099-07-01','2099-07-03',1500,3000) RETURNING booking_id")
case "$booking_id" in ''|*[!0-9]*) echo "Invalid test booking id" >&2; exit 1;; esac
payment_id=$(sql "INSERT INTO payment.payments(booking_id,amount,idem_key,status) VALUES ($booking_id,3000,'TEST-RACE-PAYMENT-$$','PENDING') RETURNING payment_id")
case "$payment_id" in ''|*[!0-9]*) echo "Invalid test payment id" >&2; exit 1;; esac
(
    psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium >"$tmpdir/cancel.out" 2>"$tmpdir/cancel.err" <<SQL
BEGIN;
UPDATE booking.bookings SET status='CANCELLED' WHERE booking_id=$booking_id;
\echo BOOKING_CANCELLED_LOCKED
SELECT pg_sleep(1);
COMMIT;
SQL
) &
cancel_pid=$!
attempt=0
until grep -q BOOKING_CANCELLED_LOCKED "$tmpdir/cancel.out"; do
    attempt=$((attempt + 1))
    if [ "$attempt" -gt 100 ]; then
        cat "$tmpdir/cancel.err" >&2
        echo "Cancellation did not acquire the booking lock" >&2
        exit 1
    fi
    sleep 0.05
done
sql "UPDATE payment.payments SET status='SUCCEEDED',paid_at=clock_timestamp() WHERE payment_id=$payment_id;" >/dev/null
wait "$cancel_pid"
result=$(sql "SELECT b.status || ':' || p.status FROM booking.bookings b JOIN payment.payments p USING (booking_id) WHERE p.payment_id=$payment_id")
if [ "$result" != 'CANCELLED:SUCCEEDED' ]; then
    echo "Payment incorrectly changed a concurrently cancelled booking: $result" >&2
    exit 1
fi
echo "Concurrent cancellation: payment is recorded and booking remains CANCELLED: OK"

booking_id=$(sql "INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount,time_pay) VALUES (1,$room_id,'2099-08-01','2099-08-03',1500,3000,clock_timestamp()+INTERVAL '2 seconds') RETURNING booking_id")
case "$booking_id" in ''|*[!0-9]*) echo "Invalid deadline test booking id" >&2; exit 1;; esac
payment_id=$(sql "INSERT INTO payment.payments(booking_id,amount,idem_key,status) VALUES ($booking_id,3000,'TEST-DEADLINE-PAYMENT-$$','PENDING') RETURNING payment_id")
case "$payment_id" in ''|*[!0-9]*) echo "Invalid deadline test payment id" >&2; exit 1;; esac
(
    psql -X -q -A -t -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d sanatorium >"$tmpdir/deadline.out" 2>"$tmpdir/deadline.err" <<SQL
BEGIN;
SELECT 1 FROM booking.bookings WHERE booking_id=$booking_id FOR NO KEY UPDATE;
\echo BOOKING_DEADLINE_LOCKED
SELECT pg_sleep(3);
COMMIT;
SQL
) &
deadline_pid=$!
attempt=0
until grep -q BOOKING_DEADLINE_LOCKED "$tmpdir/deadline.out"; do
    attempt=$((attempt + 1))
    if [ "$attempt" -gt 100 ]; then
        cat "$tmpdir/deadline.err" >&2
        echo "Deadline test did not acquire the booking lock" >&2
        exit 1
    fi
    sleep 0.05
done
if [ "$(sql "SELECT time_pay > clock_timestamp() FROM booking.bookings WHERE booking_id=$booking_id")" != t ]; then
    wait "$deadline_pid"
    echo "Deadline test did not start before expiration" >&2
    exit 1
fi
sql "UPDATE payment.payments SET status='SUCCEEDED',paid_at=clock_timestamp() WHERE payment_id=$payment_id;" >/dev/null
wait "$deadline_pid"
result=$(sql "SELECT b.status || ':' || p.status FROM booking.bookings b JOIN payment.payments p USING (booking_id) WHERE p.payment_id=$payment_id")
if [ "$result" != 'AWAITING_PAYMENT:SUCCEEDED' ]; then
    echo "Payment confirmed a booking after its deadline while waiting for a lock: $result" >&2
    exit 1
fi
echo "Deadline after lock wait: payment is recorded and booking remains AWAITING_PAYMENT: OK"
