CREATE TABLE signal_state (
    strategy_version_id UUID NOT NULL,
    symbol VARCHAR(32) NOT NULL,
    interval VARCHAR(8) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    last_as_of_kline_open_time TIMESTAMPTZ,
    current_state VARCHAR(8),
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (strategy_version_id, symbol, interval, execution_mode, run_scope),
    CONSTRAINT signal_state_pair_ck CHECK ((last_as_of_kline_open_time IS NULL) = (current_state IS NULL)),
    CONSTRAINT signal_state_state_ck CHECK (current_state IS NULL OR current_state IN ('GREEN', 'RED', 'NEUTRAL')),
    CONSTRAINT signal_state_mode_ck CHECK (execution_mode IN ('LIVE', 'PAPER', 'BACKTEST', 'SHADOW', 'EXPERIMENT')),
    CONSTRAINT signal_state_scope_ck CHECK (
        (execution_mode = 'LIVE' AND run_scope = 'live') OR
        (execution_mode = 'PAPER' AND run_scope = 'paper') OR
        (execution_mode IN ('BACKTEST', 'SHADOW', 'EXPERIMENT')
            AND run_scope ~ '^run:[A-Za-z0-9][A-Za-z0-9._-]{0,127}$')
    )
);

CREATE TABLE signal_snapshot (
    strategy_version_id UUID NOT NULL,
    symbol VARCHAR(32) NOT NULL,
    interval VARCHAR(8) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    as_of_kline_open_time TIMESTAMPTZ NOT NULL,
    status VARCHAR(16) NOT NULL,
    current_state VARCHAR(8),
    previous_state VARCHAR(8),
    score NUMERIC,
    signal_edge VARCHAR(16),
    definition_schema_version VARCHAR(64) NOT NULL,
    definition_hash VARCHAR(128),
    evidence JSONB NOT NULL,
    calculated_at TIMESTAMPTZ NOT NULL,
    recovery BOOLEAN NOT NULL,
    PRIMARY KEY (strategy_version_id, symbol, interval, execution_mode, run_scope, as_of_kline_open_time),
    CONSTRAINT signal_snapshot_status_ck CHECK (status IN ('READY', 'NOT_READY', 'FAILED')),
    CONSTRAINT signal_snapshot_state_ck CHECK (current_state IS NULL OR current_state IN ('GREEN', 'RED', 'NEUTRAL')),
    CONSTRAINT signal_snapshot_previous_ck CHECK (previous_state IS NULL OR previous_state IN ('GREEN', 'RED', 'NEUTRAL')),
    CONSTRAINT signal_snapshot_edge_ck CHECK (signal_edge IS NULL OR signal_edge IN ('BUY_TRIGGER', 'SELL_CANDIDATE', 'NONE')),
    CONSTRAINT signal_snapshot_ready_ck CHECK (
        (status = 'READY' AND current_state IS NOT NULL AND score IS NOT NULL AND signal_edge IS NOT NULL)
        OR (status <> 'READY' AND current_state IS NULL AND score IS NULL AND signal_edge IS NULL)
    ),
    CONSTRAINT signal_snapshot_score_ck CHECK (score IS NULL OR score BETWEEN -1 AND 1),
    CONSTRAINT signal_snapshot_scope_fk FOREIGN KEY
        (strategy_version_id, symbol, interval, execution_mode, run_scope)
        REFERENCES signal_state (strategy_version_id, symbol, interval, execution_mode, run_scope)
);
