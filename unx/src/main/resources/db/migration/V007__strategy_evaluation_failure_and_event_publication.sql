ALTER TABLE strategy_evaluation ADD COLUMN failure_code VARCHAR(64);
ALTER TABLE strategy_evaluation ADD CONSTRAINT strategy_evaluation_failure_code_ck CHECK (
    (status = 'FAILED' AND failure_code IS NOT NULL) OR
    (status <> 'FAILED' AND failure_code IS NULL));

-- Spring Modulith JDBC Event Publication Registry 2.1.1, PostgreSQL V2 schema.
-- Retain existing rows from installations where the framework previously initialized this table.
CREATE TABLE IF NOT EXISTS event_publication (
    id UUID NOT NULL PRIMARY KEY,
    listener_id TEXT NOT NULL,
    event_type TEXT NOT NULL,
    serialized_event TEXT NOT NULL,
    publication_date TIMESTAMPTZ NOT NULL,
    completion_date TIMESTAMPTZ,
    status TEXT,
    completion_attempts INT,
    last_resubmission_date TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS event_publication_serialized_event_hash_idx
    ON event_publication USING hash(serialized_event);
CREATE INDEX IF NOT EXISTS event_publication_by_completion_date_idx
    ON event_publication (completion_date);
