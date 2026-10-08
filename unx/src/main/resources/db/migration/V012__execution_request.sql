-- A reserved TradingIntent has at most one durable logical execution preparation.
CREATE TABLE execution_request (
    id UUID PRIMARY KEY,
    trading_intent_id UUID NOT NULL UNIQUE REFERENCES trading_intent(id),
    portfolio_id UUID NOT NULL,
    position_id UUID NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    side VARCHAR(4) NOT NULL,
    order_type VARCHAR(6) NOT NULL,
    requested_quantity NUMERIC,
    requested_quote_amount NUMERIC,
    normalized_quantity NUMERIC NOT NULL,
    normalized_price NUMERIC,
    execution_mode VARCHAR(16) NOT NULL,
    state VARCHAR(16) NOT NULL,
    client_order_id VARCHAR(36) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    revision BIGINT NOT NULL,
    CONSTRAINT execution_request_symbol_ck CHECK (symbol <> '' AND symbol = btrim(symbol)),
    CONSTRAINT execution_request_side_ck CHECK (side IN ('BUY', 'SELL')),
    CONSTRAINT execution_request_type_ck CHECK (order_type IN ('MARKET', 'LIMIT')),
    CONSTRAINT execution_request_amount_ck CHECK (
        (requested_quantity IS NOT NULL OR requested_quote_amount IS NOT NULL) AND
        (requested_quantity IS NULL OR requested_quantity > 0) AND
        (requested_quote_amount IS NULL OR requested_quote_amount > 0) AND
        normalized_quantity > 0 AND
        (normalized_price IS NULL OR normalized_price > 0) AND
        (order_type <> 'LIMIT' OR normalized_price IS NOT NULL)),
    CONSTRAINT execution_request_mode_ck CHECK (execution_mode IN ('LIVE','PAPER','BACKTEST','SHADOW','EXPERIMENT')),
    CONSTRAINT execution_request_initial_ck CHECK (state = 'PREPARED' AND revision = 0),
    CONSTRAINT execution_request_client_id_ck CHECK
        (client_order_id = 'qsp-' || replace(id::text, '-', ''))
);

CREATE INDEX execution_request_portfolio_idx ON execution_request (portfolio_id, created_at DESC, id DESC);

CREATE FUNCTION execution_request_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE source_intent trading_intent%ROWTYPE;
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
    RETURN NEW;
END $$;

CREATE TRIGGER execution_request_insert_guard BEFORE INSERT ON execution_request
    FOR EACH ROW EXECUTE FUNCTION execution_request_guard();
CREATE TRIGGER execution_request_update_guard BEFORE UPDATE ON execution_request
    FOR EACH ROW EXECUTE FUNCTION execution_request_guard();
