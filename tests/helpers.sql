-- Run table and constraint checks without creating stored routines.
DO $$
DECLARE
    v_test RECORD;
BEGIN
    FOR v_test IN SELECT * FROM test_assertions LOOP
        IF v_test.passed IS DISTINCT FROM TRUE THEN
            RAISE EXCEPTION 'TEST FAILED: %', v_test.description;
        END IF;
    END LOOP;

    FOR v_test IN SELECT * FROM test_errors LOOP
        BEGIN
            EXECUTE v_test.statement;
        EXCEPTION WHEN OTHERS THEN
            IF SQLSTATE <> v_test.expected_state THEN
                RAISE EXCEPTION 'Expected SQLSTATE %, got %: %',
                    v_test.expected_state, SQLSTATE, SQLERRM;
            END IF;
            CONTINUE;
        END;
        RAISE EXCEPTION 'Expected SQLSTATE %, but the statement succeeded: %',
            v_test.expected_state, v_test.statement;
    END LOOP;

END;
$$;
