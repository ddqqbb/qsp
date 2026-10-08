-- One StrategyDecision may create at most one durable TradingIntent, including OPEN's NULL target.
CREATE TABLE trading_intent (
    id UUID PRIMARY KEY,
    strategy_decision_id UUID NOT NULL UNIQUE,
    portfolio_id UUID NOT NULL,
    strategy_version_id UUID NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    action VARCHAR(32) NOT NULL,
    target_position_id UUID,
    requested_quote_amount NUMERIC,
    requested_quantity NUMERIC,
    execution_mode VARCHAR(16) NOT NULL,
    state VARCHAR(16) NOT NULL,
    primary_reason_code VARCHAR(100),
    reason_codes VARCHAR(100)[] NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    revision BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT trading_intent_symbol_ck CHECK (symbol <> '' AND symbol = btrim(symbol)),
    CONSTRAINT trading_intent_action_ck CHECK (
        (action = 'OPEN_POSITION' AND target_position_id IS NULL) OR
        (action = 'CLOSE_POSITION' AND target_position_id IS NOT NULL)),
    CONSTRAINT trading_intent_mode_ck CHECK (execution_mode IN ('LIVE','PAPER','BACKTEST','SHADOW','EXPERIMENT')),
    CONSTRAINT trading_intent_state_ck CHECK (state IN
        ('CREATED','ELIGIBLE','REJECTED','RESERVED','SUBMITTED','COMPLETED','CANCELLED','FAILED')),
    CONSTRAINT trading_intent_amount_ck CHECK (
        (requested_quote_amount IS NULL OR requested_quote_amount > 0) AND
        (requested_quantity IS NULL OR requested_quantity > 0)),
    CONSTRAINT trading_intent_revision_ck CHECK (revision >= 0),
    CONSTRAINT trading_intent_time_ck CHECK (updated_at >= created_at),
    CONSTRAINT trading_intent_terminal_reason_ck CHECK (
        state NOT IN ('REJECTED','CANCELLED','FAILED') OR primary_reason_code IS NOT NULL),
    CONSTRAINT trading_intent_created_ck CHECK (state <> 'CREATED' OR
        (primary_reason_code IS NULL AND cardinality(reason_codes) = 0))
);

CREATE INDEX trading_intent_history_idx ON trading_intent
    (portfolio_id, created_at DESC, id DESC);
CREATE INDEX trading_intent_target_idx ON trading_intent
    (portfolio_id, target_position_id, created_at DESC, id DESC)
    WHERE target_position_id IS NOT NULL;

CREATE FUNCTION trading_intent_guard_update() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF ROW(NEW.id, NEW.strategy_decision_id, NEW.portfolio_id, NEW.strategy_version_id,
           NEW.symbol, NEW.action, NEW.target_position_id, NEW.requested_quote_amount,
           NEW.requested_quantity, NEW.execution_mode, NEW.created_at)
       IS DISTINCT FROM
       ROW(OLD.id, OLD.strategy_decision_id, OLD.portfolio_id, OLD.strategy_version_id,
           OLD.symbol, OLD.action, OLD.target_position_id, OLD.requested_quote_amount,
           OLD.requested_quantity, OLD.execution_mode, OLD.created_at) THEN
        RAISE EXCEPTION 'immutable trading intent origin';
    END IF;
    IF NEW.revision <> OLD.revision + 1 OR NEW.updated_at < OLD.updated_at THEN
        RAISE EXCEPTION 'invalid trading intent revision or time';
    END IF;
    IF NOT ((OLD.state = 'CREATED' AND NEW.state IN ('ELIGIBLE','REJECTED','CANCELLED')) OR
            (OLD.state = 'ELIGIBLE' AND NEW.state IN ('REJECTED','RESERVED','CANCELLED')) OR
            (OLD.state = 'RESERVED' AND NEW.state IN ('SUBMITTED','CANCELLED','FAILED')) OR
            (OLD.state = 'SUBMITTED' AND NEW.state IN ('COMPLETED','FAILED'))) THEN
        RAISE EXCEPTION 'invalid trading intent state transition';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER trading_intent_update_guard BEFORE UPDATE ON trading_intent
    FOR EACH ROW EXECUTE FUNCTION trading_intent_guard_update();
