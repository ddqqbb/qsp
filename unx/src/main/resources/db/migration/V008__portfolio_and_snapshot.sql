CREATE TABLE portfolio (
    id UUID PRIMARY KEY,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    accounting_currency VARCHAR(16) NOT NULL,
    initial_capital NUMERIC NOT NULL CHECK (initial_capital >= 0),
    available_capital NUMERIC NOT NULL CHECK (available_capital >= 0),
    frozen_capital NUMERIC NOT NULL CHECK (frozen_capital >= 0),
    position_capital NUMERIC NOT NULL CHECK (position_capital >= 0),
    realized_pnl NUMERIC NOT NULL,
    revision BIGINT NOT NULL CHECK (revision >= 0),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT portfolio_scope_uq UNIQUE (execution_mode, run_scope),
    CONSTRAINT portfolio_time_ck CHECK (updated_at >= created_at),
    CONSTRAINT portfolio_capital_ck CHECK (
        available_capital + frozen_capital + position_capital = initial_capital + realized_pnl),
    CONSTRAINT portfolio_scope_ck CHECK (
        (execution_mode = 'LIVE' AND run_scope = 'live') OR
        (execution_mode = 'PAPER' AND run_scope = 'paper') OR
        (execution_mode IN ('BACKTEST', 'SHADOW', 'EXPERIMENT')
            AND run_scope ~ '^run:[A-Za-z0-9][A-Za-z0-9._-]{0,127}$'))
);

CREATE TABLE portfolio_snapshot (
    id UUID PRIMARY KEY,
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    accounting_currency VARCHAR(16) NOT NULL,
    available_capital NUMERIC NOT NULL,
    frozen_capital NUMERIC NOT NULL,
    position_capital NUMERIC NOT NULL,
    cost_basis_capital NUMERIC NOT NULL,
    realized_pnl NUMERIC NOT NULL,
    unrealized_pnl NUMERIC NOT NULL,
    total_pnl NUMERIC NOT NULL,
    equity NUMERIC NOT NULL,
    capital_utilization_status VARCHAR(16) NOT NULL,
    capital_utilization NUMERIC,
    active_position_count INT NOT NULL CHECK (active_position_count >= 0),
    as_of TIMESTAMPTZ NOT NULL,
    revision BIGINT NOT NULL CHECK (revision >= 0),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT portfolio_snapshot_capital_ck CHECK (
        available_capital >= 0 AND frozen_capital >= 0 AND position_capital >= 0
        AND cost_basis_capital = available_capital + frozen_capital + position_capital
        AND total_pnl = realized_pnl + unrealized_pnl
        AND equity = cost_basis_capital + unrealized_pnl),
    CONSTRAINT portfolio_snapshot_utilization_ck CHECK (
        (capital_utilization_status = 'NOT_AVAILABLE' AND capital_utilization IS NULL
            AND cost_basis_capital = 0) OR
        (capital_utilization_status = 'AVAILABLE' AND capital_utilization IS NOT NULL
            AND capital_utilization >= 0 AND capital_utilization <= 1
            AND cost_basis_capital > 0))
);
CREATE INDEX portfolio_snapshot_history_idx
    ON portfolio_snapshot (portfolio_id, as_of DESC, revision DESC, created_at DESC, id DESC);

CREATE FUNCTION portfolio_snapshot_immutable() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'portfolio snapshots are immutable';
END;
$$;
CREATE TRIGGER portfolio_snapshot_no_update_delete
    BEFORE UPDATE OR DELETE ON portfolio_snapshot
    FOR EACH ROW EXECUTE FUNCTION portfolio_snapshot_immutable();
