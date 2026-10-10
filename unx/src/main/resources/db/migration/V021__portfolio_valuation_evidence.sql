-- B05 is distinct from legacy caller-supplied V008 portfolio_snapshot.
CREATE TABLE portfolio_valuation_evidence (
    snapshot_id UUID PRIMARY KEY,
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    valuation_kind VARCHAR(48) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    run_identity VARCHAR(128) NOT NULL,
    market_interval VARCHAR(16) NOT NULL,
    valuation_as_of TIMESTAMPTZ NOT NULL,
    ledger_captured_at TIMESTAMPTZ,
    portfolio_revision BIGINT,
    complete_member_count INTEGER NOT NULL CHECK (complete_member_count >= -1),
    content_hash VARCHAR(64) NOT NULL CHECK (content_hash ~ '^[0-9a-f]{64}$'),
    financial_status VARCHAR(16) NOT NULL,
    market_status VARCHAR(16) NOT NULL,
    aggregation_status VARCHAR(16) NOT NULL,
    realized_pnl NUMERIC,
    unrealized_pnl NUMERIC,
    total_pnl NUMERIC,
    cost_basis_capital NUMERIC,
    equity NUMERIC,
    capital_utilization NUMERIC,
    evidence_json JSONB NOT NULL,
    persisted_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT portfolio_valuation_unknown_amount_ck CHECK (
        (aggregation_status = 'READY' AND realized_pnl IS NOT NULL
            AND unrealized_pnl IS NOT NULL AND total_pnl IS NOT NULL
            AND cost_basis_capital IS NOT NULL AND equity IS NOT NULL)
        OR (aggregation_status = 'UNAVAILABLE' AND unrealized_pnl IS NULL
            AND total_pnl IS NULL AND equity IS NULL)
    ),
    CONSTRAINT portfolio_valuation_kind_ck CHECK (
        valuation_kind IN ('CURRENT_LEDGER_AT_MARKET_BOUNDARY', 'HISTORICAL_POINT_IN_TIME'))
);

CREATE INDEX portfolio_valuation_evidence_lookup_idx
    ON portfolio_valuation_evidence(portfolio_id, valuation_as_of, snapshot_id);

CREATE FUNCTION portfolio_valuation_evidence_immutable_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'portfolio valuation evidence is immutable' USING ERRCODE = '23514';
END;
$$;

CREATE TRIGGER portfolio_valuation_evidence_immutable
BEFORE UPDATE OR DELETE ON portfolio_valuation_evidence
FOR EACH ROW EXECUTE FUNCTION portfolio_valuation_evidence_immutable_guard();
