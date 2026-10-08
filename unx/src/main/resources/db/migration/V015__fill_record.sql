-- Trading owns append-only execution facts. Financial application belongs to W06-B02.
CREATE TABLE fill_record (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES order_record(id),
    execution_request_id UUID NOT NULL REFERENCES execution_request(id),
    trading_intent_id UUID NOT NULL REFERENCES trading_intent(id),
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    strategy_version_id UUID NOT NULL,
    client_order_id VARCHAR(36) NOT NULL,
    source VARCHAR(32) NOT NULL,
    provider VARCHAR(128) NOT NULL,
    source_trade_key VARCHAR(128) NOT NULL,
    exchange_trade_id VARCHAR(128),
    symbol VARCHAR(64) NOT NULL,
    side VARCHAR(4) NOT NULL,
    execution_mode VARCHAR(16) NOT NULL,
    quantity NUMERIC NOT NULL,
    price NUMERIC NOT NULL,
    quote_amount NUMERIC NOT NULL,
    fee_amount NUMERIC NOT NULL,
    fee_asset VARCHAR(16) NOT NULL,
    accounting_currency VARCHAR(16) NOT NULL,
    fee_quote_value NUMERIC,
    fee_conversion_status VARCHAR(16) NOT NULL,
    fee_conversion_rate NUMERIC,
    fee_conversion_source VARCHAR(128),
    fee_conversion_time TIMESTAMPTZ,
    executed_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fill_source_identity_uq UNIQUE (order_id, source, provider, source_trade_key),
    CONSTRAINT fill_source_ck CHECK (
        -- No authenticated exchange Fill capture exists in B01. The columns/key are reserved
        -- for a later controlled adapter; a future forward migration must unlock this path.
        (source = 'EXCHANGE' AND FALSE) OR
        (source = 'PAPER_SIMULATOR' AND execution_mode = 'PAPER' AND exchange_trade_id IS NULL) OR
        (source = 'BACKTEST_SIMULATOR' AND execution_mode = 'BACKTEST' AND exchange_trade_id IS NULL) OR
        (source = 'SHADOW_SIMULATOR' AND execution_mode = 'SHADOW' AND exchange_trade_id IS NULL) OR
        (source = 'EXPERIMENT_SIMULATOR' AND execution_mode = 'EXPERIMENT' AND exchange_trade_id IS NULL)),
    CONSTRAINT fill_identity_ck CHECK (
        provider <> '' AND provider = btrim(provider) AND
        source_trade_key <> '' AND source_trade_key = btrim(source_trade_key) AND
        (exchange_trade_id IS NULL OR
            (exchange_trade_id <> '' AND exchange_trade_id = btrim(exchange_trade_id))) AND
        symbol <> '' AND symbol = btrim(symbol) AND side IN ('BUY', 'SELL')),
    CONSTRAINT fill_amount_ck CHECK (
        quantity > 0 AND price > 0 AND quote_amount > 0 AND
        quote_amount = quantity * price AND fee_amount >= 0 AND
        (fee_quote_value IS NULL OR fee_quote_value >= 0)),
    CONSTRAINT fill_currency_ck CHECK (
        fee_asset ~ '^[A-Z0-9]{2,16}$' AND
        accounting_currency ~ '^[A-Z0-9]{2,16}$'),
    CONSTRAINT fill_fee_ck CHECK (
        (fee_conversion_status = 'DIRECT' AND fee_asset = accounting_currency AND
            fee_quote_value IS NOT NULL AND fee_quote_value = fee_amount AND fee_conversion_rate IS NULL AND
            fee_conversion_source IS NULL AND fee_conversion_time IS NULL) OR
        (fee_conversion_status = 'CONVERTED' AND fee_asset <> accounting_currency AND
            fee_amount > 0 AND fee_quote_value IS NOT NULL AND fee_conversion_rate IS NOT NULL AND
            fee_quote_value = fee_amount * fee_conversion_rate AND
            fee_conversion_rate > 0 AND fee_conversion_source IS NOT NULL AND
            fee_conversion_source <> '' AND fee_conversion_source = btrim(fee_conversion_source) AND
            fee_conversion_time IS NOT NULL) OR
        (fee_conversion_status IN ('PENDING', 'UNAVAILABLE') AND
            fee_asset <> accounting_currency AND fee_quote_value IS NULL AND
            fee_conversion_rate IS NULL AND fee_conversion_source IS NULL AND
            fee_conversion_time IS NULL)),
    CONSTRAINT fill_time_ck CHECK (received_at >= executed_at AND
        (fee_conversion_time IS NULL OR fee_conversion_time <= received_at))
);

CREATE INDEX fill_record_portfolio_order_idx ON fill_record (portfolio_id, order_id, executed_at, id);

CREATE FUNCTION fill_record_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE source_order order_record%ROWTYPE;
        source_portfolio portfolio%ROWTYPE;
        source_position portfolio_position%ROWTYPE;
BEGIN
    SELECT * INTO source_order FROM order_record WHERE id = NEW.order_id;
    IF NOT FOUND THEN RAISE EXCEPTION 'Fill requires persisted Order'; END IF;
    SELECT * INTO source_portfolio FROM portfolio WHERE id = NEW.portfolio_id;
    IF NOT FOUND THEN RAISE EXCEPTION 'Fill requires persisted Portfolio'; END IF;
    SELECT * INTO source_position FROM portfolio_position WHERE id = NEW.position_id;
    IF NOT FOUND THEN RAISE EXCEPTION 'Fill requires persisted Position'; END IF;
    IF NEW.execution_request_id <> source_order.execution_request_id
       OR NEW.trading_intent_id <> source_order.trading_intent_id
       OR NEW.portfolio_id <> source_order.portfolio_id
       OR NEW.position_id <> source_order.position_id
       OR NEW.strategy_version_id <> source_order.strategy_version_id
       OR NEW.client_order_id <> source_order.client_order_id
       OR NEW.symbol <> source_order.symbol OR NEW.side <> source_order.side
       OR NEW.execution_mode <> source_order.execution_mode
       OR NEW.execution_mode <> source_portfolio.execution_mode
       OR NEW.accounting_currency <> source_portfolio.accounting_currency
       OR NEW.portfolio_id <> source_position.portfolio_id
       OR NEW.symbol <> source_position.symbol
       OR NEW.strategy_version_id <> source_position.strategy_version_id
       OR NEW.executed_at < source_order.created_at THEN
        RAISE EXCEPTION 'Fill source lineage does not match Order/Portfolio/Position';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER fill_record_insert_guard BEFORE INSERT ON fill_record
    FOR EACH ROW EXECUTE FUNCTION fill_record_guard();

CREATE FUNCTION fill_record_immutable() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'accepted Fill is immutable';
END $$;

CREATE TRIGGER fill_record_no_update_delete BEFORE UPDATE OR DELETE ON fill_record
    FOR EACH ROW EXECUTE FUNCTION fill_record_immutable();
