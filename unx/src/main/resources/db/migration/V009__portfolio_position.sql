CREATE TABLE portfolio_position (
    id UUID PRIMARY KEY,
    portfolio_id UUID NOT NULL REFERENCES portfolio(id),
    symbol VARCHAR(64) NOT NULL CHECK (length(trim(symbol)) > 0),
    strategy_version_id UUID NOT NULL,
    entry_trading_intent_id UUID NOT NULL UNIQUE,
    exit_definition_reference VARCHAR(512) NOT NULL CHECK (length(trim(exit_definition_reference)) > 0),
    state VARCHAR(16) NOT NULL CHECK (state IN
        ('PENDING_ENTRY', 'OPEN', 'DEEP_HOLD', 'PENDING_EXIT', 'CLOSED', 'CANCELLED', 'FAILED')),
    acquired_quantity NUMERIC NOT NULL CHECK (acquired_quantity >= 0),
    remaining_quantity NUMERIC NOT NULL CHECK (remaining_quantity >= 0),
    gross_buy_quote_amount NUMERIC NOT NULL CHECK (gross_buy_quote_amount >= 0),
    entry_fee_quote_value NUMERIC NOT NULL CHECK (entry_fee_quote_value >= 0),
    acquisition_cost NUMERIC NOT NULL CHECK (acquisition_cost >= 0),
    remaining_cost_basis NUMERIC NOT NULL CHECK (remaining_cost_basis >= 0),
    realized_pnl NUMERIC NOT NULL,
    average_entry_price NUMERIC,
    highest_price NUMERIC,
    highest_profit_rate NUMERIC,
    highest_profit_rate_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    opened_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL,
    revision BIGINT NOT NULL CHECK (revision >= 0),
    pre_exit_state VARCHAR(16) CHECK (pre_exit_state IN ('OPEN', 'DEEP_HOLD')),
    CONSTRAINT portfolio_position_quantity_ck CHECK (remaining_quantity <= acquired_quantity),
    CONSTRAINT portfolio_position_cost_ck CHECK (remaining_cost_basis <= acquisition_cost),
    CONSTRAINT portfolio_position_time_ck CHECK (updated_at >= created_at)
);

CREATE INDEX portfolio_position_history_idx ON portfolio_position
    (created_at DESC, id DESC);
CREATE INDEX portfolio_position_portfolio_state_idx ON portfolio_position (portfolio_id, state);
CREATE INDEX portfolio_position_strategy_idx ON portfolio_position (strategy_version_id);
CREATE INDEX portfolio_position_symbol_idx ON portfolio_position (symbol);

-- This records only the Position-side application of an opaque identity. Trading owns Fill.
CREATE TABLE position_fill_application (
    fill_id UUID PRIMARY KEY,
    position_id UUID NOT NULL REFERENCES portfolio_position(id),
    application_kind VARCHAR(5) NOT NULL CHECK (application_kind IN ('ENTRY', 'EXIT')),
    applied_at TIMESTAMPTZ NOT NULL
);
