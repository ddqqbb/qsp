CREATE TABLE market_kline (
    id UUID PRIMARY KEY,
    symbol VARCHAR(32) NOT NULL,
    interval VARCHAR(3) NOT NULL,
    open_time TIMESTAMPTZ NOT NULL,
    close_time TIMESTAMPTZ NOT NULL,
    open_price NUMERIC NOT NULL,
    high_price NUMERIC NOT NULL,
    low_price NUMERIC NOT NULL,
    close_price NUMERIC NOT NULL,
    base_volume NUMERIC NOT NULL,
    quote_volume NUMERIC NOT NULL,
    trade_count BIGINT NOT NULL,
    taker_buy_base_volume NUMERIC NOT NULL,
    taker_buy_quote_volume NUMERIC NOT NULL,
    state VARCHAR(6) NOT NULL,
    source VARCHAR(32) NOT NULL,
    source_event_time TIMESTAMPTZ,
    first_received_at TIMESTAMPTZ NOT NULL,
    last_received_at TIMESTAMPTZ NOT NULL,
    closed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT market_kline_natural_uk UNIQUE (symbol, interval, open_time),
    CONSTRAINT market_kline_time_ck CHECK (open_time < close_time),
    CONSTRAINT market_kline_ohlc_ck CHECK (
        open_price > 0 AND high_price > 0 AND low_price > 0 AND close_price > 0
        AND high_price >= low_price AND high_price >= open_price AND high_price >= close_price
        AND low_price <= open_price AND low_price <= close_price
    ),
    CONSTRAINT market_kline_volume_ck CHECK (
        base_volume >= 0 AND quote_volume >= 0
        AND taker_buy_base_volume >= 0 AND taker_buy_quote_volume >= 0
        AND taker_buy_base_volume <= base_volume
    ),
    CONSTRAINT market_kline_trade_count_ck CHECK (trade_count >= 0),
    CONSTRAINT market_kline_state_ck CHECK (state IN ('OPEN', 'CLOSED'))
);

CREATE INDEX market_kline_closed_open_time_idx
    ON market_kline (symbol, interval, state, open_time DESC);
