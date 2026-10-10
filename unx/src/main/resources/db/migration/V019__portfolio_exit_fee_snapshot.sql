-- B04 stores frozen prospective fee configuration only; it never changes applied Fill economics.
CREATE TABLE portfolio_exit_fee_snapshot (
    snapshot_id UUID PRIMARY KEY,
    policy_id VARCHAR(128) NOT NULL,
    version BIGINT NOT NULL CHECK (version > 0),
    content_hash VARCHAR(64) NOT NULL CHECK (content_hash ~ '^[0-9a-f]{64}$'),
    issuer_id VARCHAR(128) NOT NULL,
    source_owner VARCHAR(128) NOT NULL,
    source_fact_id UUID NOT NULL UNIQUE,
    issuance_proof_id UUID NOT NULL,
    capture_id UUID NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    run_identity VARCHAR(128) NOT NULL,
    strategy_version_id UUID,
    symbol VARCHAR(32) NOT NULL,
    side VARCHAR(4) NOT NULL CHECK (side = 'SELL'),
    quote_currency VARCHAR(16) NOT NULL,
    accounting_currency VARCHAR(16) NOT NULL,
    fee_asset VARCHAR(16) NOT NULL,
    fee_model VARCHAR(32) NOT NULL,
    quote_fee_rate NUMERIC CHECK (quote_fee_rate >= 0),
    effective_from TIMESTAMPTZ NOT NULL,
    effective_to TIMESTAMPTZ NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL,
    source_captured_at TIMESTAMPTZ NOT NULL,
    frozen_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT portfolio_exit_fee_effective_ck CHECK (effective_from < effective_to),
    CONSTRAINT portfolio_exit_fee_scope_version_uk UNIQUE NULLS NOT DISTINCT
        (execution_mode, run_scope, run_identity, strategy_version_id, symbol, policy_id, version)
);

CREATE INDEX portfolio_exit_fee_selection_idx ON portfolio_exit_fee_snapshot
    (execution_mode, run_scope, run_identity, symbol, effective_from, effective_to);

CREATE TABLE portfolio_exit_fee_conflict (
    conflict_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    snapshot_id UUID NOT NULL REFERENCES portfolio_exit_fee_snapshot(snapshot_id),
    attempted_source_fact_id UUID NOT NULL,
    attempted_content_hash VARCHAR(64) NOT NULL CHECK (attempted_content_hash ~ '^[0-9a-f]{64}$'),
    observed_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT portfolio_exit_fee_conflict_uk UNIQUE
        (snapshot_id, attempted_source_fact_id, attempted_content_hash)
);

CREATE TABLE portfolio_exit_fee_revocation (
    revocation_id UUID PRIMARY KEY,
    snapshot_id UUID NOT NULL REFERENCES portfolio_exit_fee_snapshot(snapshot_id),
    source_fact_id UUID NOT NULL UNIQUE,
    issuance_proof_id UUID NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
);

CREATE FUNCTION portfolio_exit_fee_immutable_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP <> 'INSERT' THEN
        RAISE EXCEPTION 'frozen exit fee evidence is immutable' USING ERRCODE = '23514';
    END IF;
    IF TG_TABLE_NAME = 'portfolio_exit_fee_snapshot' THEN
        NEW.frozen_at := clock_timestamp();
    ELSE
        NEW.observed_at := clock_timestamp();
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER portfolio_exit_fee_snapshot_immutable
BEFORE INSERT OR UPDATE OR DELETE ON portfolio_exit_fee_snapshot
FOR EACH ROW EXECUTE FUNCTION portfolio_exit_fee_immutable_guard();

CREATE TRIGGER portfolio_exit_fee_conflict_immutable
BEFORE INSERT OR UPDATE OR DELETE ON portfolio_exit_fee_conflict
FOR EACH ROW EXECUTE FUNCTION portfolio_exit_fee_immutable_guard();

CREATE TRIGGER portfolio_exit_fee_revocation_immutable
BEFORE INSERT OR UPDATE OR DELETE ON portfolio_exit_fee_revocation
FOR EACH ROW EXECUTE FUNCTION portfolio_exit_fee_immutable_guard();
