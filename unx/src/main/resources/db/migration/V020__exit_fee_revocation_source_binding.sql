-- Forward-only R1 repair. Existing V019 withdrawal rows retain unknown binding evidence.
ALTER TABLE portfolio_exit_fee_revocation
    ADD COLUMN issuer_id VARCHAR(128),
    ADD COLUMN original_source_fact_id UUID,
    ADD COLUMN original_issuance_proof_id UUID,
    ADD COLUMN original_content_hash VARCHAR(64);

ALTER TABLE portfolio_exit_fee_revocation
    ADD CONSTRAINT portfolio_exit_fee_revocation_binding_ck CHECK (
        issuer_id IS NOT NULL AND original_source_fact_id IS NOT NULL
        AND original_issuance_proof_id IS NOT NULL AND original_content_hash IS NOT NULL
        AND original_content_hash ~ '^[0-9a-f]{64}$'
    ) NOT VALID;

-- A different withdrawal proof for one frozen version must not silently coexist.
-- Any pre-existing duplicate V019 targets cause migration failure rather than data deletion.
CREATE UNIQUE INDEX portfolio_exit_fee_revocation_target_uk
    ON portfolio_exit_fee_revocation (snapshot_id);

CREATE FUNCTION portfolio_exit_fee_revocation_binding_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    frozen portfolio_exit_fee_snapshot%ROWTYPE;
BEGIN
    SELECT * INTO frozen FROM portfolio_exit_fee_snapshot
        WHERE snapshot_id = NEW.snapshot_id FOR SHARE;
    IF NOT FOUND OR frozen.issuer_id <> NEW.issuer_id
            OR frozen.source_fact_id <> NEW.original_source_fact_id
            OR frozen.issuance_proof_id <> NEW.original_issuance_proof_id
            OR frozen.content_hash <> NEW.original_content_hash THEN
        RAISE EXCEPTION 'exit fee revocation source does not match frozen target'
            USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER portfolio_exit_fee_revocation_binding
BEFORE INSERT ON portfolio_exit_fee_revocation
FOR EACH ROW EXECUTE FUNCTION portfolio_exit_fee_revocation_binding_guard();
