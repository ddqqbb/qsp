-- B02 adds an audit projection. V016 economic tables and historical APPLIED rows are untouched.
CREATE TABLE sell_allocation_evidence (
    fill_id UUID PRIMARY KEY REFERENCES fill_record(id),
    order_id UUID NOT NULL REFERENCES order_record(id),
    trading_intent_id UUID NOT NULL REFERENCES trading_intent(id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    strategy_version_id UUID NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    gross_quantity NUMERIC NOT NULL CHECK (gross_quantity > 0),
    gross_sell_quote NUMERIC NOT NULL CHECK (gross_sell_quote > 0),
    fee_asset VARCHAR(16) NOT NULL,
    fee_amount NUMERIC NOT NULL CHECK (fee_amount >= 0),
    fee_quote_value NUMERIC NOT NULL CHECK (fee_quote_value >= 0),
    fee_evidence_id UUID REFERENCES fee_valuation_evidence(evidence_id),
    net_sell_income NUMERIC NOT NULL,
    released_cost_basis NUMERIC NOT NULL CHECK (released_cost_basis > 0),
    realized_pnl NUMERIC NOT NULL,
    entry_cost_basis NUMERIC NOT NULL CHECK (entry_cost_basis > 0),
    opened_at TIMESTAMPTZ NOT NULL,
    exit_executed_at TIMESTAMPTZ NOT NULL,
    holding_duration_micros BIGINT NOT NULL CHECK (holding_duration_micros >= 0),
    position_before_revision BIGINT NOT NULL,
    position_after_revision BIGINT NOT NULL,
    position_before_quantity NUMERIC NOT NULL,
    position_after_quantity NUMERIC NOT NULL,
    position_before_cost NUMERIC NOT NULL,
    position_after_cost NUMERIC NOT NULL,
    position_before_realized NUMERIC NOT NULL,
    position_after_realized NUMERIC NOT NULL,
    portfolio_before_revision BIGINT NOT NULL,
    portfolio_after_revision BIGINT NOT NULL,
    portfolio_before_available NUMERIC NOT NULL,
    portfolio_after_available NUMERIC NOT NULL,
    portfolio_before_position_capital NUMERIC NOT NULL,
    portfolio_after_position_capital NUMERIC NOT NULL,
    portfolio_before_realized NUMERIC NOT NULL,
    portfolio_after_realized NUMERIC NOT NULL,
    applied_at TIMESTAMPTZ NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT sell_allocation_math_ck CHECK (
        net_sell_income = gross_sell_quote - fee_quote_value
        AND realized_pnl = net_sell_income - released_cost_basis
        AND position_after_revision = position_before_revision + 1
        AND portfolio_after_revision = portfolio_before_revision + 1
        AND position_before_quantity - position_after_quantity = gross_quantity
        AND position_before_cost - position_after_cost = released_cost_basis
        AND position_after_realized - position_before_realized = realized_pnl
        AND portfolio_after_available - portfolio_before_available = net_sell_income
        AND portfolio_before_position_capital - portfolio_after_position_capital = released_cost_basis
        AND portfolio_after_realized - portfolio_before_realized = realized_pnl
        AND entry_cost_basis >= position_before_cost
        AND exit_executed_at >= opened_at
        AND applied_at >= exit_executed_at AND recorded_at >= applied_at)
);
CREATE INDEX sell_allocation_portfolio_fill_idx ON sell_allocation_evidence(portfolio_id, fill_id);

CREATE TABLE trade_record (
    fill_id UUID PRIMARY KEY REFERENCES sell_allocation_evidence(fill_id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    realized_pnl NUMERIC NOT NULL,
    released_cost_basis NUMERIC NOT NULL CHECK (released_cost_basis > 0),
    realized_profit_rate NUMERIC NOT NULL,
    return_policy_id VARCHAR(64) NOT NULL CHECK (return_policy_id = 'QSP-05F-v1.2-RETURN-1'),
    recorded_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX trade_record_portfolio_fill_idx ON trade_record(portfolio_id, fill_id);

CREATE FUNCTION sell_audit_immutable() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'SELL allocation and TradeRecord are immutable';
END $$;
CREATE TRIGGER sell_allocation_immutable BEFORE UPDATE OR DELETE ON sell_allocation_evidence
    FOR EACH ROW EXECUTE FUNCTION sell_audit_immutable();
CREATE TRIGGER trade_record_immutable BEFORE UPDATE OR DELETE ON trade_record
    FOR EACH ROW EXECUTE FUNCTION sell_audit_immutable();

-- An audit pair is original settlement evidence only when it is inserted before
-- the same Fill first becomes APPLIED. V016 already makes an APPLIED application
-- immutable, so a grandfathered legacy Fill cannot be returned to a pending state.
-- Row locking also serializes a direct insert racing the APPLIED transition.
CREATE FUNCTION sell_audit_original_application() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE application_state VARCHAR(32);
BEGIN
    SELECT state INTO application_state FROM fill_financial_application
        WHERE fill_id = NEW.fill_id FOR UPDATE;
    IF application_state IS NULL OR application_state = 'APPLIED' THEN
        RAISE EXCEPTION 'SELL audit must precede the original APPLIED transition';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER sell_allocation_original_application BEFORE INSERT ON sell_allocation_evidence
    FOR EACH ROW EXECUTE FUNCTION sell_audit_original_application();
CREATE TRIGGER trade_record_original_application BEFORE INSERT ON trade_record
    FOR EACH ROW EXECUTE FUNCTION sell_audit_original_application();

-- Exact rational comparison verifies the Java return policy without SQL division rounding.
CREATE FUNCTION sell_return_rate_matches(profit NUMERIC, cost NUMERIC, rate NUMERIC)
RETURNS BOOLEAN LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE exponent INTEGER;
        factor NUMERIC;
        scaled NUMERIC;
        remainder NUMERIC;
        integral NUMERIC;
        expected NUMERIC;
BEGIN
    IF profit IS NULL OR cost IS NULL OR rate IS NULL OR cost <= 0 THEN RETURN FALSE; END IF;
    IF rate * cost = profit THEN RETURN TRUE; END IF; -- exact terminating quotient
    IF profit = 0 THEN RETURN FALSE; END IF;
    exponent := floor(log(10, abs(profit)))::integer - floor(log(10, cost))::integer;
    WHILE abs(profit) < cost * power(10::numeric, exponent) LOOP exponent := exponent - 1; END LOOP;
    WHILE abs(profit) >= cost * power(10::numeric, exponent + 1) LOOP exponent := exponent + 1; END LOOP;
    factor := power(10::numeric, 17 - exponent);
    scaled := abs(profit) * factor;
    remainder := mod(scaled, cost);
    integral := (scaled - remainder) / cost;
    IF remainder * 2 > cost OR (remainder * 2 = cost AND mod(integral, 2) = 1) THEN
        integral := integral + 1;
    END IF;
    expected := sign(profit) * integral / factor;
    RETURN rate = expected;
END $$;

-- Deferred checks permit audit insert before the V016 APPLIED transition in one transaction.
CREATE FUNCTION sell_audit_integrity() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE f fill_record%ROWTYPE;
        a fill_financial_application%ROWTYPE;
        e fee_valuation_evidence%ROWTYPE;
        x sell_allocation_evidence%ROWTYPE;
        t trade_record%ROWTYPE;
        p portfolio%ROWTYPE;
        pos portfolio_position%ROWTYPE;
BEGIN
    SELECT * INTO f FROM fill_record WHERE id = NEW.fill_id;
    SELECT * INTO a FROM fill_financial_application WHERE fill_id = NEW.fill_id;
    SELECT * INTO x FROM sell_allocation_evidence WHERE fill_id = NEW.fill_id;
    SELECT * INTO t FROM trade_record WHERE fill_id = NEW.fill_id;
    IF f.id IS NULL OR f.side <> 'SELL' OR a.state IS DISTINCT FROM 'APPLIED'
       OR x.fill_id IS NULL OR t.fill_id IS NULL
       OR a.order_id <> f.order_id OR a.position_id <> f.position_id
       OR a.portfolio_id <> f.portfolio_id
       OR x.order_id <> f.order_id OR x.trading_intent_id <> f.trading_intent_id
       OR x.portfolio_id <> f.portfolio_id OR x.position_id <> f.position_id
       OR x.strategy_version_id <> f.strategy_version_id
       OR x.execution_mode <> f.execution_mode
       OR x.gross_quantity <> f.quantity OR x.gross_sell_quote <> f.quote_amount
       OR x.fee_asset <> f.fee_asset OR x.fee_amount <> f.fee_amount
       OR x.exit_executed_at <> f.executed_at OR x.applied_at <> a.applied_at
       OR x.fee_evidence_id IS DISTINCT FROM a.fee_evidence_id
       OR t.portfolio_id <> x.portfolio_id OR t.position_id <> x.position_id
       OR t.realized_pnl <> x.realized_pnl OR t.released_cost_basis <> x.released_cost_basis
       OR t.return_policy_id <> 'QSP-05F-v1.2-RETURN-1'
       OR NOT sell_return_rate_matches(x.realized_pnl, x.released_cost_basis, t.realized_profit_rate)
       OR t.recorded_at <> x.recorded_at THEN
        RAISE EXCEPTION 'SELL audit identity or economic evidence mismatch';
    END IF;
    SELECT * INTO p FROM portfolio WHERE id = f.portfolio_id;
    SELECT * INTO pos FROM portfolio_position WHERE id = f.position_id;
    IF x.run_scope <> p.run_scope OR p.execution_mode <> x.execution_mode
       OR pos.portfolio_id <> x.portfolio_id
       OR pos.strategy_version_id <> x.strategy_version_id
       OR pos.opened_at <> x.opened_at
       OR pos.revision < x.position_after_revision
       OR p.revision < x.portfolio_after_revision
       OR x.holding_duration_micros <> extract(epoch FROM (x.exit_executed_at - x.opened_at)) * 1000000
       OR (pos.revision = x.position_after_revision AND
           (pos.remaining_quantity <> x.position_after_quantity
            OR pos.remaining_cost_basis <> x.position_after_cost
            OR pos.realized_pnl <> x.position_after_realized))
       OR (p.revision = x.portfolio_after_revision AND
           (p.available_capital <> x.portfolio_after_available
            OR p.position_capital <> x.portfolio_after_position_capital
            OR p.realized_pnl <> x.portfolio_after_realized)) THEN
        RAISE EXCEPTION 'SELL audit scope or revision mismatch';
    END IF;
    IF f.fee_conversion_status IN ('PENDING','UNAVAILABLE') THEN
        SELECT * INTO e FROM fee_valuation_evidence WHERE evidence_id = x.fee_evidence_id;
        IF e.evidence_id IS NULL OR e.fill_id <> f.id OR e.fee_quote_value <> x.fee_quote_value THEN
            RAISE EXCEPTION 'SELL audit fee evidence is not bound to this Fill';
        END IF;
    ELSIF x.fee_evidence_id IS NOT NULL OR f.fee_quote_value <> x.fee_quote_value THEN
        RAISE EXCEPTION 'SELL audit actual Fill fee mismatch';
    END IF;
    RETURN NULL;
END $$;
CREATE CONSTRAINT TRIGGER sell_allocation_integrity AFTER INSERT ON sell_allocation_evidence
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION sell_audit_integrity();
CREATE CONSTRAINT TRIGGER trade_record_integrity AFTER INSERT ON trade_record
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION sell_audit_integrity();

-- Historical APPLIED rows are grandfathered, but every new transition to APPLIED requires audit.
CREATE FUNCTION new_sell_application_requires_audit() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM fill_record WHERE id = NEW.fill_id AND side = 'SELL')
       AND (NOT EXISTS (SELECT 1 FROM sell_allocation_evidence WHERE fill_id = NEW.fill_id)
            OR NOT EXISTS (SELECT 1 FROM trade_record WHERE fill_id = NEW.fill_id)) THEN
        RAISE EXCEPTION 'new APPLIED SELL requires immutable allocation and TradeRecord';
    END IF;
    RETURN NULL;
END $$;
CREATE CONSTRAINT TRIGGER new_sell_application_audit_insert AFTER INSERT ON fill_financial_application
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW
    WHEN (NEW.state = 'APPLIED') EXECUTE FUNCTION new_sell_application_requires_audit();
CREATE CONSTRAINT TRIGGER new_sell_application_audit_transition AFTER UPDATE ON fill_financial_application
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW
    WHEN (NEW.state = 'APPLIED' AND OLD.state IS DISTINCT FROM 'APPLIED')
    EXECUTE FUNCTION new_sell_application_requires_audit();
