-- Existing CLOSED rows have no provable first-close transition. Keep them unqualified.
ALTER TABLE market_kline ADD COLUMN first_accepted_closed_at TIMESTAMPTZ;

CREATE TABLE market_kline_closed_conflict (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kline_id UUID NOT NULL REFERENCES market_kline(id),
    observed_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT market_kline_closed_conflict_key_uk UNIQUE (kline_id)
);

CREATE FUNCTION market_kline_closed_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        IF OLD.state = 'CLOSED' THEN
            RAISE EXCEPTION 'CLOSED market fact cannot be deleted' USING ERRCODE = '23514';
        END IF;
        RETURN OLD;
    END IF;
    IF TG_OP = 'INSERT' THEN
        IF NEW.state = 'CLOSED' THEN
            NEW.first_accepted_closed_at := clock_timestamp();
        ELSE
            NEW.first_accepted_closed_at := NULL;
        END IF;
        RETURN NEW;
    END IF;
    IF OLD.state = 'CLOSED' THEN
        RAISE EXCEPTION 'CLOSED market fact cannot be updated' USING ERRCODE = '23514';
    END IF;
    IF NEW.state = 'CLOSED' THEN
        NEW.first_accepted_closed_at := clock_timestamp();
    ELSE
        NEW.first_accepted_closed_at := NULL;
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER market_kline_closed_guard_trigger
BEFORE INSERT OR UPDATE OR DELETE ON market_kline
FOR EACH ROW EXECUTE FUNCTION market_kline_closed_guard();

CREATE FUNCTION market_kline_closed_conflict_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        NEW.observed_at := clock_timestamp();
        RETURN NEW;
    END IF;
    RAISE EXCEPTION 'CLOSED market conflict evidence is immutable' USING ERRCODE = '23514';
END;
$$;

CREATE TRIGGER market_kline_closed_conflict_guard_trigger
BEFORE INSERT OR UPDATE OR DELETE ON market_kline_closed_conflict
FOR EACH ROW EXECUTE FUNCTION market_kline_closed_conflict_guard();

CREATE INDEX market_kline_valuation_idx
    ON market_kline (symbol, interval, open_time DESC, id DESC)
    WHERE state = 'CLOSED';
