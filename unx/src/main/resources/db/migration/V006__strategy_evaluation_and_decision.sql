CREATE TABLE strategy_evaluation (
    id UUID PRIMARY KEY,
    strategy_version_id UUID NOT NULL REFERENCES strategy_version(id) ON DELETE RESTRICT,
    config_snapshot_id UUID NOT NULL,
    symbol VARCHAR(32) NOT NULL,
    interval VARCHAR(8) NOT NULL,
    as_of_kline_open_time TIMESTAMPTZ NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    runtime_code_revision VARCHAR(255) NOT NULL CHECK (length(runtime_code_revision) > 0),
    status VARCHAR(16) NOT NULL CHECK (status IN ('STARTED', 'COMPLETED', 'SKIPPED', 'FAILED')),
    started_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT strategy_evaluation_snapshot_fk FOREIGN KEY (config_snapshot_id, strategy_version_id)
        REFERENCES strategy_config_snapshot(id, strategy_version_id) ON DELETE RESTRICT,
    CONSTRAINT strategy_evaluation_kline_fk FOREIGN KEY (symbol, interval, as_of_kline_open_time)
        REFERENCES market_kline(symbol, interval, open_time) ON DELETE RESTRICT,
    CONSTRAINT strategy_evaluation_key_uk UNIQUE
        (strategy_version_id, symbol, interval, as_of_kline_open_time, execution_mode, run_scope),
    CONSTRAINT strategy_evaluation_scope_ck CHECK (
        (execution_mode = 'LIVE' AND run_scope = 'live') OR
        (execution_mode = 'PAPER' AND run_scope = 'paper') OR
        (execution_mode IN ('BACKTEST', 'SHADOW', 'EXPERIMENT')
            AND run_scope ~ '^run:[A-Za-z0-9][A-Za-z0-9._-]{0,127}$')),
    CONSTRAINT strategy_evaluation_time_ck CHECK (created_at >= started_at AND
        ((status = 'STARTED' AND completed_at IS NULL) OR
         (status <> 'STARTED' AND completed_at IS NOT NULL AND completed_at >= started_at)))
);

CREATE TABLE strategy_decision (
    id UUID PRIMARY KEY,
    evaluation_id UUID NOT NULL REFERENCES strategy_evaluation(id) ON DELETE RESTRICT,
    decision_type VARCHAR(16) NOT NULL CHECK (decision_type IN ('BUY', 'SELL', 'HOLD', 'SKIP', 'NO_ACTION')),
    target_position_id UUID,
    primary_reason_code VARCHAR(64) NOT NULL,
    reason_codes_json JSONB NOT NULL CHECK (jsonb_typeof(reason_codes_json) = 'array'),
    evidence_json JSONB NOT NULL CHECK (jsonb_typeof(evidence_json) = 'object'),
    evidence_schema_version VARCHAR(16) NOT NULL,
    strategy_version_id UUID NOT NULL,
    config_snapshot_id UUID NOT NULL,
    signal_strategy_version_id UUID,
    signal_symbol VARCHAR(32),
    signal_interval VARCHAR(8),
    signal_execution_mode VARCHAR(16),
    signal_run_scope VARCHAR(132),
    signal_as_of_kline_open_time TIMESTAMPTZ,
    as_of_kline_open_time TIMESTAMPTZ NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT strategy_decision_target_ck CHECK (
        (decision_type IN ('SELL', 'HOLD') AND target_position_id IS NOT NULL) OR
        (decision_type IN ('BUY', 'SKIP', 'NO_ACTION') AND target_position_id IS NULL)),
    CONSTRAINT strategy_decision_signal_pair_ck CHECK (
        (signal_strategy_version_id IS NULL AND signal_symbol IS NULL AND signal_interval IS NULL
         AND signal_execution_mode IS NULL AND signal_run_scope IS NULL AND signal_as_of_kline_open_time IS NULL)
        OR (signal_strategy_version_id IS NOT NULL AND signal_symbol IS NOT NULL AND signal_interval IS NOT NULL
         AND signal_execution_mode IS NOT NULL AND signal_run_scope IS NOT NULL AND signal_as_of_kline_open_time IS NOT NULL)),
    CONSTRAINT strategy_decision_signal_fk FOREIGN KEY
        (signal_strategy_version_id, signal_symbol, signal_interval, signal_execution_mode,
         signal_run_scope, signal_as_of_kline_open_time)
        REFERENCES signal_snapshot(strategy_version_id, symbol, interval, execution_mode,
                                   run_scope, as_of_kline_open_time) ON DELETE RESTRICT
);

CREATE UNIQUE INDEX strategy_decision_fact_uk ON strategy_decision
    (evaluation_id, decision_type, target_position_id) NULLS NOT DISTINCT;

CREATE FUNCTION strategy_evaluation_closed_kline_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM market_kline k WHERE k.symbol = NEW.symbol
        AND k.interval = NEW.interval AND k.open_time = NEW.as_of_kline_open_time
        AND k.state = 'CLOSED') THEN
        RAISE EXCEPTION 'StrategyEvaluation requires exact CLOSED MarketKline';
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER strategy_evaluation_closed_kline BEFORE INSERT ON strategy_evaluation
    FOR EACH ROW EXECUTE FUNCTION strategy_evaluation_closed_kline_guard();

CREATE FUNCTION strategy_evaluation_history_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'UPDATE' AND OLD.status = 'STARTED'
        AND NEW.status IN ('COMPLETED', 'SKIPPED', 'FAILED')
        AND NEW.id = OLD.id
        AND NEW.strategy_version_id = OLD.strategy_version_id
        AND NEW.config_snapshot_id = OLD.config_snapshot_id
        AND NEW.symbol = OLD.symbol AND NEW.interval = OLD.interval
        AND NEW.as_of_kline_open_time = OLD.as_of_kline_open_time
        AND NEW.execution_mode = OLD.execution_mode AND NEW.run_scope = OLD.run_scope
        AND NEW.runtime_code_revision = OLD.runtime_code_revision
        AND NEW.started_at = OLD.started_at AND NEW.created_at = OLD.created_at THEN
        RETURN NEW;
    END IF;
    RAISE EXCEPTION 'StrategyEvaluation history is immutable';
END;
$$;
CREATE TRIGGER strategy_evaluation_history_change BEFORE UPDATE OR DELETE ON strategy_evaluation
    FOR EACH ROW EXECUTE FUNCTION strategy_evaluation_history_guard();

CREATE FUNCTION strategy_decision_history_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'StrategyDecision history is immutable';
END;
$$;
CREATE TRIGGER strategy_decision_history_change BEFORE UPDATE OR DELETE ON strategy_decision
    FOR EACH ROW EXECUTE FUNCTION strategy_decision_history_guard();
