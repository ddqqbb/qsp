CREATE TABLE capital_reservation (
    reservation_id UUID PRIMARY KEY,
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    trading_intent_id UUID NOT NULL UNIQUE,
    strategy_version_id UUID NOT NULL,
    position_id UUID NOT NULL UNIQUE REFERENCES portfolio_position(id),
    accounting_currency VARCHAR(16) NOT NULL CHECK (length(trim(accounting_currency)) > 0),
    requested_amount NUMERIC NOT NULL CHECK (requested_amount > 0),
    reserved_amount NUMERIC NOT NULL CHECK (reserved_amount > 0),
    consumed_amount NUMERIC NOT NULL CHECK (consumed_amount >= 0),
    released_amount NUMERIC NOT NULL CHECK (released_amount >= 0),
    state VARCHAR(20) NOT NULL CHECK (state IN
        ('RESERVED', 'PARTIALLY_CONSUMED', 'CONSUMED', 'RELEASED')),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    revision BIGINT NOT NULL CHECK (revision >= 0),
    CONSTRAINT capital_reservation_amount_ck CHECK (
        requested_amount = reserved_amount
        AND consumed_amount + released_amount <= reserved_amount),
    CONSTRAINT capital_reservation_time_ck CHECK (updated_at >= created_at),
    CONSTRAINT capital_reservation_state_ck CHECK (
        (consumed_amount + released_amount = reserved_amount AND
            ((released_amount = 0 AND state = 'CONSUMED') OR
             (released_amount > 0 AND state = 'RELEASED')))
        OR
        (consumed_amount + released_amount < reserved_amount AND
            ((consumed_amount = 0 AND state = 'RESERVED') OR
             (consumed_amount > 0 AND state = 'PARTIALLY_CONSUMED'))))
);
CREATE INDEX capital_reservation_history_idx ON capital_reservation
    (portfolio_id, created_at DESC, reservation_id DESC);

-- The paired Position must belong to the same Portfolio, origin and intent.
-- Deferred validation permits Position insertion before reservation in one transaction.
CREATE FUNCTION capital_reservation_position_match() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM portfolio_position p WHERE p.id = NEW.position_id
        AND p.portfolio_id = NEW.portfolio_id
        AND p.strategy_version_id = NEW.strategy_version_id
        AND p.entry_trading_intent_id = NEW.trading_intent_id) THEN
        RAISE EXCEPTION 'capital reservation Position lineage mismatch';
    END IF;
    RETURN NEW;
END;
$$;
CREATE CONSTRAINT TRIGGER capital_reservation_position_match_trigger
    AFTER INSERT OR UPDATE ON capital_reservation DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION capital_reservation_position_match();
