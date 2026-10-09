-- W06-B02: distinct local financial application, independent of external Order observation.
CREATE TABLE fill_financial_application (
    fill_id UUID PRIMARY KEY REFERENCES fill_record(id),
    order_id UUID NOT NULL REFERENCES order_record(id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    state VARCHAR(32) NOT NULL CHECK (state IN
        ('PENDING_FEE_VALUATION', 'PENDING_AUTHORITY', 'READY_TO_APPLY', 'STALE_EXIT_FLOW', 'APPLIED')),
    fee_evidence_id UUID,
    applied_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fill_financial_application_state_ck CHECK (
        (state = 'APPLIED' AND applied_at IS NOT NULL) OR
        (state <> 'APPLIED' AND applied_at IS NULL))
);

CREATE TABLE order_applied_fill_totals (
    order_id UUID PRIMARY KEY REFERENCES order_record(id),
    applied_quantity NUMERIC NOT NULL DEFAULT 0 CHECK (applied_quantity >= 0),
    applied_quote_amount NUMERIC NOT NULL DEFAULT 0 CHECK (applied_quote_amount >= 0),
    applied_fill_count BIGINT NOT NULL DEFAULT 0 CHECK (applied_fill_count >= 0)
);

-- Every admitted CLOSE generation retains its identity and terminal audit fact.
-- The active row is locked with its Position in every SELL application.
CREATE TABLE position_exit_flow (
    trading_intent_id UUID PRIMARY KEY REFERENCES trading_intent(id),
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    order_id UUID UNIQUE REFERENCES order_record(id) DEFERRABLE INITIALLY DEFERRED,
    state VARCHAR(16) NOT NULL CHECK (state IN ('ACTIVE', 'CANCELLED', 'COMPLETED')),
    started_at TIMESTAMPTZ NOT NULL,
    ended_at TIMESTAMPTZ,
    terminal_order_status VARCHAR(16),
    observed_quantity NUMERIC,
    observed_quote NUMERIC,
    persisted_quantity NUMERIC,
    persisted_quote NUMERIC,
    CONSTRAINT position_exit_flow_terminal_ck CHECK (
        (state = 'ACTIVE' AND ended_at IS NULL AND terminal_order_status IS NULL)
        OR (state = 'COMPLETED' AND order_id IS NOT NULL AND ended_at IS NOT NULL)
        OR (state = 'CANCELLED' AND order_id IS NOT NULL AND ended_at IS NOT NULL
            AND terminal_order_status IN ('CANCELLED', 'REJECTED', 'EXPIRED', 'FAILED')
            AND observed_quantity IS NOT NULL AND observed_quote IS NOT NULL
            AND persisted_quantity IS NOT NULL AND persisted_quote IS NOT NULL
            AND observed_quantity >= 0 AND observed_quote >= 0
            AND observed_quantity = persisted_quantity AND observed_quote = persisted_quote))
);
CREATE UNIQUE INDEX position_exit_flow_one_active ON position_exit_flow(position_id)
    WHERE state = 'ACTIVE';

CREATE FUNCTION position_exit_flow_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE o order_record%ROWTYPE;
        local_quantity NUMERIC;
        local_quote NUMERIC;
BEGIN
    IF TG_OP = 'DELETE' THEN RAISE EXCEPTION 'exit flow audit cannot be deleted'; END IF;
    IF TG_OP = 'UPDATE' AND (OLD.state <> 'ACTIVE' OR
        OLD.trading_intent_id <> NEW.trading_intent_id OR
        OLD.position_id <> NEW.position_id OR OLD.portfolio_id <> NEW.portfolio_id OR
        OLD.started_at <> NEW.started_at OR
        (OLD.order_id IS NOT NULL AND OLD.order_id IS DISTINCT FROM NEW.order_id)) THEN
        RAISE EXCEPTION 'exit flow identity or terminal audit is immutable';
    END IF;
    IF TG_OP = 'UPDATE' AND NEW.state = 'CANCELLED' THEN
        SELECT * INTO o FROM order_record WHERE id = NEW.order_id FOR UPDATE;
        SELECT coalesce(sum(quantity), 0), coalesce(sum(quote_amount), 0)
            INTO local_quantity, local_quote FROM fill_record WHERE order_id = NEW.order_id;
        IF o.id IS NULL OR o.status <> NEW.terminal_order_status
           OR o.status NOT IN ('CANCELLED', 'REJECTED', 'EXPIRED', 'FAILED')
           OR o.trading_intent_id <> NEW.trading_intent_id
           OR o.position_id <> NEW.position_id OR o.portfolio_id <> NEW.portfolio_id
           OR o.executed_quantity <> NEW.observed_quantity
           OR o.cumulative_quote_amount <> NEW.observed_quote
           OR local_quantity <> NEW.persisted_quantity
           OR local_quote <> NEW.persisted_quote THEN
            RAISE EXCEPTION 'exit cancellation lacks complete terminal Fill evidence';
        END IF;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER position_exit_flow_write_guard BEFORE UPDATE OR DELETE ON position_exit_flow
    FOR EACH ROW EXECUTE FUNCTION position_exit_flow_guard();

-- Deferral permits Order creation after the Position lock while checking the committed identity.
CREATE FUNCTION position_exit_flow_lineage_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE f position_exit_flow%ROWTYPE;
        p portfolio_position%ROWTYPE;
        i trading_intent%ROWTYPE;
        o order_record%ROWTYPE;
BEGIN
    SELECT * INTO f FROM position_exit_flow WHERE trading_intent_id = NEW.trading_intent_id;
    SELECT * INTO p FROM portfolio_position WHERE id = f.position_id;
    SELECT * INTO i FROM trading_intent WHERE id = f.trading_intent_id;
    IF p.id IS NULL OR i.id IS NULL OR i.action <> 'CLOSE_POSITION'
       OR i.state NOT IN ('RESERVED', 'SUBMITTED', 'COMPLETED', 'CANCELLED', 'FAILED')
       OR i.target_position_id <> f.position_id OR i.portfolio_id <> f.portfolio_id
       OR p.portfolio_id <> f.portfolio_id OR i.symbol <> p.symbol
       OR i.strategy_version_id <> p.strategy_version_id
       OR (f.state = 'ACTIVE' AND p.state <> 'PENDING_EXIT')
       OR (f.state = 'CANCELLED' AND p.state NOT IN ('OPEN', 'DEEP_HOLD'))
       OR (f.state = 'COMPLETED' AND p.state <> 'CLOSED') THEN
        RAISE EXCEPTION 'exit flow does not match admitted Intent and Position';
    END IF;
    IF f.order_id IS NOT NULL THEN
        SELECT * INTO o FROM order_record WHERE id = f.order_id;
        IF o.id IS NULL OR o.side <> 'SELL' OR o.trading_intent_id <> f.trading_intent_id
           OR o.position_id <> f.position_id OR o.portfolio_id <> f.portfolio_id
           OR o.symbol <> p.symbol OR o.strategy_version_id <> p.strategy_version_id THEN
            RAISE EXCEPTION 'exit flow Order identity mismatch';
        END IF;
    END IF;
    RETURN NULL;
END $$;
CREATE CONSTRAINT TRIGGER position_exit_flow_lineage_check
    AFTER INSERT OR UPDATE ON position_exit_flow DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION position_exit_flow_lineage_guard();

-- A terminal observed Order is only financially final after complete local Fill coverage.
CREATE TABLE entry_order_finalization (
    order_id UUID PRIMARY KEY REFERENCES order_record(id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    observed_terminal_status VARCHAR(16) NOT NULL CHECK (observed_terminal_status IN
        ('FILLED', 'CANCELLED', 'REJECTED', 'EXPIRED', 'FAILED')),
    local_applied_quantity NUMERIC NOT NULL CHECK (local_applied_quantity >= 0),
    local_applied_quote NUMERIC NOT NULL CHECK (local_applied_quote >= 0),
    released_reservation NUMERIC NOT NULL CHECK (released_reservation >= 0),
    finalized_at TIMESTAMPTZ NOT NULL
);

CREATE FUNCTION entry_order_finalization_immutable() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'entry Order finalization is immutable';
END $$;
CREATE TRIGGER entry_order_finalization_no_update_delete BEFORE UPDATE OR DELETE ON entry_order_finalization
    FOR EACH ROW EXECUTE FUNCTION entry_order_finalization_immutable();

CREATE FUNCTION entry_order_finalization_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE o order_record%ROWTYPE;
        local_totals order_applied_fill_totals%ROWTYPE;
BEGIN
    SELECT * INTO o FROM order_record WHERE id = NEW.order_id FOR UPDATE;
    SELECT * INTO local_totals FROM order_applied_fill_totals WHERE order_id = NEW.order_id;
    IF NOT FOUND THEN
        local_totals.applied_quantity := 0;
        local_totals.applied_quote_amount := 0;
    END IF;
    IF o.id IS NULL OR o.side <> 'BUY' OR o.status <> NEW.observed_terminal_status
       OR o.portfolio_id <> NEW.portfolio_id OR o.position_id <> NEW.position_id
       OR o.executed_quantity <> NEW.local_applied_quantity
       OR o.cumulative_quote_amount <> NEW.local_applied_quote
       OR local_totals.applied_quantity <> NEW.local_applied_quantity
       OR local_totals.applied_quote_amount <> NEW.local_applied_quote
       OR EXISTS (SELECT 1 FROM fill_record f LEFT JOIN fill_financial_application a
            ON a.fill_id = f.id AND a.state = 'APPLIED'
            WHERE f.order_id = NEW.order_id AND a.fill_id IS NULL) THEN
        RAISE EXCEPTION 'entry Order is not completely reconciled for finalization';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER entry_order_finalization_insert_guard BEFORE INSERT ON entry_order_finalization
    FOR EACH ROW EXECUTE FUNCTION entry_order_finalization_guard();

CREATE FUNCTION fill_after_entry_finalization_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    PERFORM 1 FROM portfolio WHERE id = NEW.portfolio_id FOR UPDATE;
    PERFORM 1 FROM order_record WHERE id = NEW.order_id FOR UPDATE;
    IF EXISTS (SELECT 1 FROM entry_order_finalization WHERE order_id = NEW.order_id) THEN
        RAISE EXCEPTION 'entry Order finalization forbids a later Fill';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER fill_after_entry_finalization_insert_guard BEFORE INSERT ON fill_record
    FOR EACH ROW EXECUTE FUNCTION fill_after_entry_finalization_guard();

-- Portfolio owns the exact gross denominator; Position owns its exact gross quote numerator.
CREATE TABLE position_gross_buy_totals (
    position_id UUID PRIMARY KEY REFERENCES portfolio_position(id),
    gross_traded_buy_base_quantity NUMERIC NOT NULL CHECK (gross_traded_buy_base_quantity > 0),
    gross_buy_quote_amount NUMERIC NOT NULL CHECK (gross_buy_quote_amount > 0),
    applied_buy_fill_count BIGINT NOT NULL CHECK (applied_buy_fill_count > 0)
);

-- One effective evidence per Fill before application. All accepted evidence is immutable.
CREATE TABLE fee_valuation_evidence (
    evidence_id UUID PRIMARY KEY,
    fill_id UUID NOT NULL UNIQUE REFERENCES fill_record(id),
    issuer VARCHAR(128) NOT NULL,
    authority_type VARCHAR(32) NOT NULL CHECK (authority_type IN
        ('PAPER_FIXTURE', 'BACKTEST_FIXTURE', 'SHADOW_FIXTURE', 'EXPERIMENT_FIXTURE')),
    source_evidence_key VARCHAR(128) NOT NULL,
    original_fee_amount NUMERIC NOT NULL CHECK (original_fee_amount >= 0),
    original_fee_asset VARCHAR(16) NOT NULL,
    accounting_currency VARCHAR(16) NOT NULL,
    valuation_status VARCHAR(16) NOT NULL CHECK (valuation_status IN ('DIRECT', 'CONVERTED')),
    conversion_rate NUMERIC,
    fee_quote_value NUMERIC NOT NULL CHECK (fee_quote_value >= 0),
    conversion_source VARCHAR(128),
    conversion_as_of TIMESTAMPTZ,
    source_fact_at TIMESTAMPTZ NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    predecessor_evidence_id UUID,
    CONSTRAINT fee_valuation_source_uq UNIQUE (issuer, authority_type, source_evidence_key),
    CONSTRAINT fee_valuation_math_ck CHECK (
        (valuation_status = 'DIRECT' AND original_fee_asset = accounting_currency
            AND fee_quote_value = original_fee_amount AND conversion_rate IS NULL
            AND conversion_source IS NULL AND conversion_as_of IS NULL) OR
        (valuation_status = 'CONVERTED' AND original_fee_asset <> accounting_currency
            AND conversion_rate > 0
            AND fee_quote_value = original_fee_amount * conversion_rate
            AND conversion_source IS NOT NULL AND conversion_as_of IS NOT NULL))
);

ALTER TABLE fill_financial_application ADD CONSTRAINT fill_application_evidence_fk
    FOREIGN KEY (fee_evidence_id) REFERENCES fee_valuation_evidence(evidence_id);

CREATE FUNCTION fee_valuation_evidence_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE f fill_record%ROWTYPE;
BEGIN
    IF TG_OP <> 'INSERT' THEN RAISE EXCEPTION 'FeeValuationEvidence is append-only'; END IF;
    SELECT * INTO f FROM fill_record WHERE id = NEW.fill_id;
    IF NOT FOUND OR f.fee_conversion_status NOT IN ('PENDING', 'UNAVAILABLE')
       OR f.fee_amount <> NEW.original_fee_amount
       OR f.fee_asset <> NEW.original_fee_asset
       OR f.accounting_currency <> NEW.accounting_currency
       OR NEW.source_fact_at > NEW.recorded_at
       OR (NEW.conversion_as_of IS NOT NULL AND NEW.conversion_as_of > NEW.recorded_at)
       OR NEW.predecessor_evidence_id IS NOT NULL THEN
        RAISE EXCEPTION 'FeeValuationEvidence contradicts immutable Fill or initial evidence';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER fee_valuation_evidence_insert_guard BEFORE INSERT ON fee_valuation_evidence
    FOR EACH ROW EXECUTE FUNCTION fee_valuation_evidence_guard();
CREATE TRIGGER fee_valuation_evidence_no_update_delete BEFORE UPDATE OR DELETE ON fee_valuation_evidence
    FOR EACH ROW EXECUTE FUNCTION fee_valuation_evidence_guard();

CREATE FUNCTION fill_financial_application_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE f fill_record%ROWTYPE;
BEGIN
    IF TG_OP = 'DELETE' THEN RAISE EXCEPTION 'Fill financial application cannot be deleted'; END IF;
    SELECT * INTO f FROM fill_record WHERE id = NEW.fill_id;
    IF NOT FOUND OR f.order_id <> NEW.order_id OR f.portfolio_id <> NEW.portfolio_id
       OR f.position_id <> NEW.position_id THEN
        RAISE EXCEPTION 'Fill application lineage mismatch';
    END IF;
    IF TG_OP = 'UPDATE' AND (OLD.state = 'APPLIED'
       OR OLD.fill_id <> NEW.fill_id OR OLD.order_id <> NEW.order_id
       OR OLD.portfolio_id <> NEW.portfolio_id OR OLD.position_id <> NEW.position_id
       OR OLD.fee_evidence_id IS NOT NULL AND OLD.fee_evidence_id IS DISTINCT FROM NEW.fee_evidence_id) THEN
        RAISE EXCEPTION 'Fill application identity or applied settlement is immutable';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER fill_financial_application_write_guard BEFORE INSERT OR UPDATE OR DELETE
    ON fill_financial_application FOR EACH ROW EXECUTE FUNCTION fill_financial_application_guard();
