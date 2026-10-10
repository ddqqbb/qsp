-- A separate immutable document keeps all pre-correction V021 JSON and hashes intact.
CREATE TABLE position_net_profit_rate_evidence (
    snapshot_id UUID PRIMARY KEY REFERENCES portfolio_valuation_evidence(snapshot_id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    portfolio_revision BIGINT NOT NULL,
    valuation_as_of TIMESTAMPTZ NOT NULL,
    content_hash VARCHAR(64) NOT NULL CHECK (content_hash ~ '^[0-9a-f]{64}$'),
    evidence_json JSONB NOT NULL,
    persisted_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
);

-- §149 requires the derived rate itself in unrestricted NUMERIC, not only JSON.
CREATE TABLE position_net_profit_rate_amount (
    snapshot_id UUID NOT NULL REFERENCES position_net_profit_rate_evidence(snapshot_id),
    position_id UUID NOT NULL,
    position_revision BIGINT NOT NULL,
    kind VARCHAR(40) NOT NULL CHECK (kind IN (
        'FULL_ACTUAL_CLOSED', 'CURRENT_ESTIMATED_FULL_POSITION', 'UNAVAILABLE')),
    original_acquisition_cost NUMERIC,
    net_profit NUMERIC,
    net_profit_rate NUMERIC,
    return_policy_id VARCHAR(80),
    PRIMARY KEY (snapshot_id, position_id),
    CONSTRAINT position_net_profit_rate_amount_status_ck CHECK (
        (kind = 'UNAVAILABLE' AND net_profit IS NULL AND net_profit_rate IS NULL
            AND return_policy_id IS NULL)
        OR (kind <> 'UNAVAILABLE' AND original_acquisition_cost > 0
            AND net_profit IS NOT NULL AND net_profit_rate IS NOT NULL
            AND return_policy_id = 'QSP-05F-v1.2-RETURN-1')
    )
);

CREATE TRIGGER position_net_profit_rate_evidence_immutable
BEFORE UPDATE OR DELETE ON position_net_profit_rate_evidence
FOR EACH ROW EXECUTE FUNCTION portfolio_valuation_evidence_immutable_guard();

CREATE TRIGGER position_net_profit_rate_amount_immutable
BEFORE UPDATE OR DELETE ON position_net_profit_rate_amount
FOR EACH ROW EXECUTE FUNCTION portfolio_valuation_evidence_immutable_guard();
