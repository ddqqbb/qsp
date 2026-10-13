-- B02 owns observation provenance. No prior Position or APPLIED Fill is retro-certified.
CREATE TABLE portfolio_peak_genesis (
    position_id UUID PRIMARY KEY REFERENCES portfolio_position(id),
    created_at TIMESTAMPTZ NOT NULL,
    initial_revision BIGINT NOT NULL CHECK (initial_revision >= 0)
);

CREATE FUNCTION portfolio_peak_record_genesis() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.highest_profit_rate IS NULL AND NEW.highest_profit_rate_at IS NULL
       AND NEW.highest_price IS NULL AND NEW.state = 'PENDING_ENTRY' THEN
        INSERT INTO portfolio_peak_genesis(position_id, created_at, initial_revision)
            VALUES (NEW.id, NEW.created_at, NEW.revision);
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER portfolio_peak_genesis_insert AFTER INSERT ON portfolio_position
    FOR EACH ROW EXECUTE FUNCTION portfolio_peak_record_genesis();

-- V016 APPLIED is the economic authority. This append-only witness records future
-- transitions in the same transaction, after W06 has locked Portfolio then Position.
-- applied_at alone is deliberately not used as an order: equal clock instants are valid.
CREATE TABLE portfolio_applied_event_epoch (
    position_id UUID NOT NULL REFERENCES portfolio_peak_genesis(position_id),
    event_sequence BIGINT NOT NULL CHECK (event_sequence > 0),
    fill_id UUID NOT NULL UNIQUE REFERENCES fill_financial_application(fill_id),
    side VARCHAR(4) NOT NULL CHECK (side IN ('BUY', 'SELL')),
    applied_at TIMESTAMPTZ NOT NULL,
    position_revision BIGINT NOT NULL,
    portfolio_revision BIGINT NOT NULL,
    PRIMARY KEY(position_id, event_sequence)
);

CREATE FUNCTION portfolio_peak_record_applied_epoch() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p portfolio_position%ROWTYPE;
        portfolio_revision_now BIGINT;
        fill_side VARCHAR(4);
        next_sequence BIGINT;
BEGIN
    IF NEW.state <> 'APPLIED' OR
       (TG_OP = 'UPDATE' AND OLD.state = 'APPLIED') THEN RETURN NEW; END IF;
    -- A pre-V023 Position has no certified genesis and remains non-SELL.
    IF NOT EXISTS (SELECT 1 FROM portfolio_peak_genesis WHERE position_id = NEW.position_id)
       THEN RETURN NEW; END IF;
    SELECT * INTO p FROM portfolio_position WHERE id = NEW.position_id FOR UPDATE;
    SELECT revision INTO portfolio_revision_now FROM portfolio WHERE id = NEW.portfolio_id;
    SELECT side INTO fill_side FROM fill_record WHERE id = NEW.fill_id;
    IF p.id IS NULL OR p.portfolio_id <> NEW.portfolio_id
       OR portfolio_revision_now IS NULL OR fill_side IS NULL
       OR NOT EXISTS (SELECT 1 FROM position_fill_application
                      WHERE fill_id = NEW.fill_id AND position_id = NEW.position_id
                        AND application_kind = CASE fill_side WHEN 'BUY' THEN 'ENTRY' ELSE 'EXIT' END)
       THEN RAISE EXCEPTION 'APPLIED epoch lacks same-transaction Position proof'; END IF;
    SELECT coalesce(max(event_sequence), 0) + 1 INTO next_sequence
        FROM portfolio_applied_event_epoch WHERE position_id = NEW.position_id;
    INSERT INTO portfolio_applied_event_epoch(position_id, event_sequence, fill_id, side,
            applied_at, position_revision, portfolio_revision)
        VALUES (NEW.position_id, next_sequence, NEW.fill_id, fill_side,
                NEW.applied_at, p.revision, portfolio_revision_now);
    RETURN NEW;
END $$;
CREATE TRIGGER portfolio_peak_applied_epoch_insert AFTER INSERT ON fill_financial_application
    FOR EACH ROW WHEN (NEW.state = 'APPLIED') EXECUTE FUNCTION portfolio_peak_record_applied_epoch();
CREATE TRIGGER portfolio_peak_applied_epoch_update AFTER UPDATE ON fill_financial_application
    FOR EACH ROW WHEN (NEW.state = 'APPLIED' AND OLD.state IS DISTINCT FROM 'APPLIED')
    EXECUTE FUNCTION portfolio_peak_record_applied_epoch();

CREATE FUNCTION portfolio_peak_immutable() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Portfolio Peak provenance is append-only';
END $$;
CREATE TRIGGER portfolio_peak_genesis_immutable BEFORE UPDATE OR DELETE ON portfolio_peak_genesis
    FOR EACH ROW EXECUTE FUNCTION portfolio_peak_immutable();
CREATE TRIGGER portfolio_applied_epoch_immutable BEFORE UPDATE OR DELETE ON portfolio_applied_event_epoch
    FOR EACH ROW EXECUTE FUNCTION portfolio_peak_immutable();

CREATE TABLE portfolio_peak_observation (
    semantic_key_hash VARCHAR(64) PRIMARY KEY CHECK (semantic_key_hash ~ '^[0-9a-f]{64}$'),
    position_id UUID NOT NULL REFERENCES portfolio_peak_genesis(position_id),
    origin_strategy_version_id UUID NOT NULL,
    config_snapshot_id UUID NOT NULL,
    exit_definition_reference VARCHAR(512) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    market_interval VARCHAR(8) NOT NULL,
    market_bar_id UUID NOT NULL REFERENCES market_kline(id),
    market_bar_sequence BIGINT NOT NULL,
    market_open_time TIMESTAMPTZ NOT NULL,
    market_close_time TIMESTAMPTZ NOT NULL,
    market_first_accepted_closed_at TIMESTAMPTZ NOT NULL,
    market_committed_at TIMESTAMPTZ NOT NULL,
    financial_epoch_sequence BIGINT NOT NULL CHECK (financial_epoch_sequence > 0),
    financial_epoch_hash VARCHAR(64) NOT NULL CHECK (financial_epoch_hash ~ '^[0-9a-f]{64}$'),
    snapshot_id UUID NOT NULL REFERENCES position_net_profit_rate_evidence(snapshot_id),
    snapshot_content_hash VARCHAR(64) NOT NULL CHECK (snapshot_content_hash ~ '^[0-9a-f]{64}$'),
    source_content_hash VARCHAR(64) NOT NULL CHECK (source_content_hash ~ '^[0-9a-f]{64}$'),
    source_identity_hash VARCHAR(64) NOT NULL CHECK (source_identity_hash ~ '^[0-9a-f]{64}$'),
    position_revision BIGINT NOT NULL,
    portfolio_revision BIGINT NOT NULL,
    original_cost NUMERIC NOT NULL CHECK (original_cost > 0),
    net_profit NUMERIC NOT NULL,
    effective_peak_cost NUMERIC NOT NULL CHECK (effective_peak_cost > 0),
    effective_peak_profit NUMERIC NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    purpose VARCHAR(24) NOT NULL DEFAULT 'PEAK_OBSERVATION'
        CHECK (purpose = 'PEAK_OBSERVATION'),
    CONSTRAINT portfolio_peak_observation_fraction_ck CHECK (
        effective_peak_profit * original_cost >= net_profit * effective_peak_cost),
    CONSTRAINT portfolio_peak_observation_semantic_uq UNIQUE
        (position_id, origin_strategy_version_id, execution_mode, run_scope, symbol,
         market_interval, market_bar_id, market_bar_sequence, financial_epoch_sequence, purpose)
);
CREATE INDEX portfolio_peak_observation_order_idx
    ON portfolio_peak_observation(position_id, market_bar_sequence, financial_epoch_sequence);
CREATE TRIGGER portfolio_peak_observation_immutable BEFORE UPDATE OR DELETE ON portfolio_peak_observation
    FOR EACH ROW EXECUTE FUNCTION portfolio_peak_immutable();

CREATE TABLE portfolio_peak_state (
    position_id UUID PRIMARY KEY REFERENCES portfolio_peak_genesis(position_id),
    origin_strategy_version_id UUID NOT NULL,
    config_snapshot_id UUID NOT NULL,
    exit_definition_reference VARCHAR(512) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    run_scope VARCHAR(132) NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    market_interval VARCHAR(8) NOT NULL,
    original_cost NUMERIC NOT NULL CHECK (original_cost > 0),
    peak_cost NUMERIC NOT NULL CHECK (peak_cost > 0),
    peak_profit NUMERIC NOT NULL,
    last_market_bar_sequence BIGINT NOT NULL,
    last_market_first_accepted_closed_at TIMESTAMPTZ NOT NULL,
    last_financial_epoch_sequence BIGINT NOT NULL CHECK (last_financial_epoch_sequence > 0),
    last_observation_key_hash VARCHAR(64) NOT NULL
        REFERENCES portfolio_peak_observation(semantic_key_hash),
    revision BIGINT NOT NULL CHECK (revision > 0)
);

CREATE FUNCTION portfolio_peak_state_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE admitted portfolio_peak_observation%ROWTYPE;
BEGIN
    IF TG_OP = 'DELETE' THEN RAISE EXCEPTION 'qualified Peak cannot be deleted'; END IF;
    SELECT * INTO admitted FROM portfolio_peak_observation
     WHERE semantic_key_hash = NEW.last_observation_key_hash;
    IF admitted.semantic_key_hash IS NULL OR
       admitted.position_id <> NEW.position_id OR
       admitted.origin_strategy_version_id <> NEW.origin_strategy_version_id OR
       admitted.config_snapshot_id <> NEW.config_snapshot_id OR
       admitted.exit_definition_reference <> NEW.exit_definition_reference OR
       admitted.execution_mode <> NEW.execution_mode OR
       admitted.run_scope <> NEW.run_scope OR
       admitted.symbol <> NEW.symbol OR
       admitted.market_interval <> NEW.market_interval OR
       admitted.original_cost <> NEW.original_cost OR
       admitted.effective_peak_cost <> NEW.peak_cost OR
       admitted.effective_peak_profit <> NEW.peak_profit OR
       admitted.market_bar_sequence <> NEW.last_market_bar_sequence OR
       admitted.market_first_accepted_closed_at <> NEW.last_market_first_accepted_closed_at OR
       admitted.financial_epoch_sequence <> NEW.last_financial_epoch_sequence THEN
        RAISE EXCEPTION 'qualified Peak state lacks matching admitted observation';
    END IF;
    IF TG_OP = 'INSERT' AND NEW.revision <> 1 THEN
        RAISE EXCEPTION 'qualified Peak state must start at revision one';
    END IF;
    IF TG_OP = 'UPDATE' AND (
        OLD.position_id <> NEW.position_id OR
        OLD.origin_strategy_version_id <> NEW.origin_strategy_version_id OR
        OLD.config_snapshot_id <> NEW.config_snapshot_id OR
        OLD.exit_definition_reference <> NEW.exit_definition_reference OR
        OLD.execution_mode <> NEW.execution_mode OR OLD.run_scope <> NEW.run_scope OR
        OLD.symbol <> NEW.symbol OR OLD.market_interval <> NEW.market_interval OR
        OLD.original_cost <> NEW.original_cost OR
        NEW.peak_profit * OLD.peak_cost < OLD.peak_profit * NEW.peak_cost OR
        NEW.last_market_bar_sequence < OLD.last_market_bar_sequence OR
        (NEW.last_market_bar_sequence = OLD.last_market_bar_sequence AND
         NEW.last_financial_epoch_sequence <= OLD.last_financial_epoch_sequence) OR
        NEW.last_financial_epoch_sequence < OLD.last_financial_epoch_sequence OR
        NEW.last_market_first_accepted_closed_at < OLD.last_market_first_accepted_closed_at OR
        NEW.revision <> OLD.revision + 1) THEN
        RAISE EXCEPTION 'qualified Peak state cannot rebase, decrease, or repeat';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER portfolio_peak_state_write_guard BEFORE INSERT OR UPDATE OR DELETE ON portfolio_peak_state
    FOR EACH ROW EXECUTE FUNCTION portfolio_peak_state_guard();
