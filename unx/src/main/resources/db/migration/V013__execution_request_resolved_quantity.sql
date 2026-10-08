-- Preserve original requested fields and separately freeze the CLOSE normalization input.
ALTER TABLE execution_request ADD COLUMN resolved_quantity NUMERIC;
COMMENT ON COLUMN execution_request.resolved_quantity IS
    'SELL input before normalization: original requested_quantity, else locked Position remaining_quantity; NULL for BUY';

-- Historical explicit SELL inputs are reconstructible from immutable requested facts.
-- Never infer historical default inputs from today's Position or normalized output.
DO $$ BEGIN
    IF EXISTS (SELECT 1 FROM execution_request WHERE side = 'SELL' AND requested_quantity IS NULL) THEN
        RAISE EXCEPTION 'historical SELL without requested quantity requires authoritative reconstruction';
    END IF;
END $$;
ALTER TABLE execution_request DISABLE TRIGGER execution_request_update_guard;
UPDATE execution_request SET resolved_quantity = requested_quantity WHERE side = 'SELL';
ALTER TABLE execution_request ENABLE TRIGGER execution_request_update_guard;

ALTER TABLE execution_request DROP CONSTRAINT execution_request_amount_ck;
ALTER TABLE execution_request ADD CONSTRAINT execution_request_amount_ck CHECK (
    (side = 'SELL' OR requested_quantity IS NOT NULL OR requested_quote_amount IS NOT NULL) AND
    (requested_quantity IS NULL OR requested_quantity > 0) AND
    (requested_quote_amount IS NULL OR requested_quote_amount > 0) AND
    normalized_quantity > 0 AND
    (normalized_price IS NULL OR normalized_price > 0) AND
    (order_type <> 'LIMIT' OR normalized_price IS NOT NULL));
ALTER TABLE execution_request ADD CONSTRAINT execution_request_resolved_quantity_ck CHECK (
    (side = 'BUY' AND resolved_quantity IS NULL) OR
    (side = 'SELL' AND resolved_quantity IS NOT NULL AND resolved_quantity > 0
        AND normalized_quantity <= resolved_quantity
        AND (requested_quantity IS NULL OR requested_quantity = resolved_quantity)));

CREATE OR REPLACE FUNCTION execution_request_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE source_intent trading_intent%ROWTYPE;
        source_position portfolio_position%ROWTYPE;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        RAISE EXCEPTION 'execution request is immutable in B01';
    END IF;
    SELECT * INTO source_intent FROM trading_intent WHERE id = NEW.trading_intent_id FOR UPDATE;
    IF NOT FOUND OR source_intent.state <> 'RESERVED'
       OR source_intent.portfolio_id <> NEW.portfolio_id
       OR source_intent.symbol <> NEW.symbol
       OR source_intent.execution_mode <> NEW.execution_mode
       OR source_intent.requested_quantity IS DISTINCT FROM NEW.requested_quantity
       OR source_intent.requested_quote_amount IS DISTINCT FROM NEW.requested_quote_amount
       OR (source_intent.action = 'OPEN_POSITION' AND NEW.side <> 'BUY')
       OR (source_intent.action = 'CLOSE_POSITION' AND
           (NEW.side <> 'SELL' OR source_intent.target_position_id <> NEW.position_id)) THEN
        RAISE EXCEPTION 'execution request requires matching reserved intent';
    END IF;
    IF NEW.side = 'SELL' THEN
        SELECT * INTO source_position FROM portfolio_position WHERE id = NEW.position_id FOR UPDATE;
        IF NOT FOUND OR source_position.state <> 'PENDING_EXIT'
           OR source_position.portfolio_id <> NEW.portfolio_id
           OR source_position.symbol <> NEW.symbol
           OR source_position.strategy_version_id <> source_intent.strategy_version_id
           OR NEW.resolved_quantity IS DISTINCT FROM
               COALESCE(source_intent.requested_quantity, source_position.remaining_quantity)
           OR NEW.resolved_quantity > source_position.remaining_quantity THEN
            RAISE EXCEPTION 'resolved exit quantity requires matching locked Position';
        END IF;
    END IF;
    RETURN NEW;
END $$;
