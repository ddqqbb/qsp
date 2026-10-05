CREATE TABLE strategy (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE', 'DISABLED', 'ARCHIVED')),
    current_champion_version_id UUID,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    row_version BIGINT NOT NULL DEFAULT 0,
    CHECK (updated_at >= created_at)
);

CREATE TABLE strategy_version (
    id UUID PRIMARY KEY,
    strategy_id UUID NOT NULL REFERENCES strategy(id) ON DELETE RESTRICT,
    version_number INTEGER NOT NULL CHECK (version_number > 0),
    status VARCHAR(16) NOT NULL CHECK (status IN ('DRAFT', 'CANDIDATE', 'SHADOW', 'CHAMPION', 'RETIRED')),
    definition_json JSONB NOT NULL,
    definition_hash CHAR(64),
    config_snapshot_id UUID,
    draft_snapshot_id UUID NOT NULL,
    code_revision VARCHAR(255),
    creator_type VARCHAR(16) NOT NULL CHECK (creator_type IN ('HUMAN', 'SYSTEM', 'AI_RESEARCH')),
    creator_id VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    frozen_at TIMESTAMPTZ,
    retired_at TIMESTAMPTZ,
    UNIQUE (strategy_id, version_number),
    UNIQUE (id, strategy_id),
    CHECK ((status = 'DRAFT' AND definition_hash IS NULL AND config_snapshot_id IS NULL AND frozen_at IS NULL)
        OR (status <> 'DRAFT' AND definition_hash IS NOT NULL AND config_snapshot_id IS NOT NULL
            AND frozen_at IS NOT NULL)),
    CHECK (definition_hash IS NULL OR definition_hash ~ '^[0-9a-f]{64}$')
);

CREATE UNIQUE INDEX strategy_one_champion_idx ON strategy_version(strategy_id) WHERE status = 'CHAMPION';

CREATE TABLE strategy_config_snapshot (
    id UUID PRIMARY KEY,
    strategy_version_id UUID NOT NULL UNIQUE REFERENCES strategy_version(id) ON DELETE RESTRICT,
    schema_version VARCHAR(64) NOT NULL,
    config_json JSONB NOT NULL,
    config_hash CHAR(64) NOT NULL CHECK (config_hash ~ '^[0-9a-f]{64}$'),
    created_at TIMESTAMPTZ NOT NULL,
    creator_type VARCHAR(16) NOT NULL CHECK (creator_type IN ('HUMAN', 'SYSTEM', 'AI_RESEARCH')),
    creator_id VARCHAR(255) NOT NULL,
    UNIQUE (id, strategy_version_id)
);

ALTER TABLE strategy_version ADD CONSTRAINT strategy_version_snapshot_fk
    FOREIGN KEY (config_snapshot_id, id)
    REFERENCES strategy_config_snapshot(id, strategy_version_id) ON DELETE RESTRICT;

ALTER TABLE strategy ADD CONSTRAINT strategy_champion_fk
    FOREIGN KEY (current_champion_version_id, id)
    REFERENCES strategy_version(id, strategy_id) ON DELETE RESTRICT;

CREATE FUNCTION strategy_version_history_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        RAISE EXCEPTION 'StrategyVersion history cannot be deleted';
    END IF;
    IF OLD.status <> 'DRAFT' AND (
        NEW.definition_json IS DISTINCT FROM OLD.definition_json OR
        NEW.definition_hash IS DISTINCT FROM OLD.definition_hash OR
        NEW.config_snapshot_id IS DISTINCT FROM OLD.config_snapshot_id OR
        NEW.draft_snapshot_id IS DISTINCT FROM OLD.draft_snapshot_id OR
        NEW.code_revision IS DISTINCT FROM OLD.code_revision OR
        NEW.strategy_id IS DISTINCT FROM OLD.strategy_id OR
        NEW.version_number IS DISTINCT FROM OLD.version_number OR
        NEW.creator_type IS DISTINCT FROM OLD.creator_type OR
        NEW.creator_id IS DISTINCT FROM OLD.creator_id OR
        NEW.created_at IS DISTINCT FROM OLD.created_at OR
        NEW.frozen_at IS DISTINCT FROM OLD.frozen_at
    ) THEN
        RAISE EXCEPTION 'Frozen StrategyVersion definition cannot change';
    END IF;
    IF NEW.status IS DISTINCT FROM OLD.status AND NOT (
        (OLD.status = 'DRAFT' AND NEW.status = 'CANDIDATE') OR
        (OLD.status = 'CANDIDATE' AND NEW.status IN ('SHADOW', 'RETIRED')) OR
        (OLD.status = 'SHADOW' AND NEW.status IN ('CHAMPION', 'RETIRED')) OR
        (OLD.status = 'CHAMPION' AND NEW.status = 'RETIRED')
    ) THEN
        RAISE EXCEPTION 'Invalid StrategyVersion lifecycle transition';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER strategy_version_history_update BEFORE UPDATE OR DELETE ON strategy_version
    FOR EACH ROW EXECUTE FUNCTION strategy_version_history_guard();

CREATE FUNCTION strategy_snapshot_history_guard() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'StrategyConfigSnapshot is immutable';
END;
$$;

CREATE TRIGGER strategy_snapshot_history_change BEFORE UPDATE OR DELETE ON strategy_config_snapshot
    FOR EACH ROW EXECUTE FUNCTION strategy_snapshot_history_guard();

CREATE FUNCTION strategy_champion_consistency_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    affected_strategy_id UUID;
    champion_id UUID;
    champion_count INTEGER;
BEGIN
    IF TG_TABLE_NAME = 'strategy' THEN
        affected_strategy_id := NEW.id;
    ELSE
        affected_strategy_id := NEW.strategy_id;
    END IF;
    SELECT current_champion_version_id INTO champion_id FROM strategy WHERE id = affected_strategy_id;
    SELECT count(*) INTO champion_count FROM strategy_version
      WHERE strategy_id = affected_strategy_id AND status = 'CHAMPION';
    IF (champion_id IS NULL AND champion_count <> 0)
       OR (champion_id IS NOT NULL AND
           (champion_count <> 1 OR NOT EXISTS (
               SELECT 1 FROM strategy_version WHERE id = champion_id
                   AND strategy_id = affected_strategy_id AND status = 'CHAMPION')))
    THEN
        RAISE EXCEPTION 'Strategy Champion reference is inconsistent';
    END IF;
    RETURN NEW;
END;
$$;

CREATE CONSTRAINT TRIGGER strategy_champion_consistency
    AFTER INSERT OR UPDATE ON strategy DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION strategy_champion_consistency_guard();

CREATE CONSTRAINT TRIGGER strategy_version_champion_consistency
    AFTER INSERT OR UPDATE ON strategy_version DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION strategy_champion_consistency_guard();
